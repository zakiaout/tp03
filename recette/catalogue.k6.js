import http from 'k6/http';
import { check, fail } from 'k6';
import { Trend, Counter } from 'k6/metrics';

const api = __ENV.API_URL || 'http://localhost:8080/bibliotech/api';
const latence = new Trend('catalogue_latence', true);
const requetes = new Counter('catalogue_requetes');

export const options = {
    scenarios: {
        amorcage: {
            executor: 'constant-arrival-rate',
            exec: 'echauffer',
            rate: 60,
            timeUnit: '1s',
            duration: '12s',
            preAllocatedVUs: 25,
            gracefulStop: '3s',
        },
        catalogue: {
            startTime: '15s',
            executor: 'constant-arrival-rate',
            rate: 100,
            timeUnit: '1s',
            duration: '20s',
            preAllocatedVUs: 70,
            maxVUs: 180,
            gracefulStop: '5s',
        },
    },
    summaryTrendStats: ['p(50)', 'p(95)', 'p(99)', 'max'],
    thresholds: {
        checks: ['rate==1'],
        catalogue_requetes: ['count>=1999'],
        'dropped_iterations{scenario:catalogue}': ['count==0'],
    },
};

export function setup() {
    if (!__ENV.PASSWORD) fail('Définissez PASSWORD pour le compte local de recette.');
    const login = http.post(api + '/login', JSON.stringify({
        login: __ENV.LOGIN || 'alice',
        password: __ENV.PASSWORD,
    }), { headers: { 'Content-Type': 'application/json' } });
    if (login.status !== 200) fail('Impossible de se connecter à la base de recette.');
    const token = login.json('token');
    const params = { headers: { Authorization: 'Bearer ' + token } };
    for (let i = 0; i < 3; i++) {
        const amorcage = http.batch(Array.from({ length: 12 }, () => ['GET', api + '/livres', null, params]));
        if (amorcage.some(r => r.status !== 200)) fail('Échec de la mise en température du catalogue.');
    }
    return { token };
}

function getCatalogue(data) {
    return http.get(api + '/livres?page=0&size=20', {
        headers: { Authorization: 'Bearer ' + data.token },
    });
}

export function echauffer(data) {
    getCatalogue(data);
}

export default function (data) {
    const reponse = getCatalogue(data);
    latence.add(reponse.timings.duration);
    requetes.add(1);
    check(reponse, { 'le catalogue répond HTTP 200': r => r.status === 200 });
}

export function handleSummary(data) {
    const ms = data.metrics.catalogue_latence.values;
    const nb = data.metrics.catalogue_requetes.values.count;
    const resultat = {
        route: 'GET /api/livres?page=0&size=20',
        cible_rps: 100,
        duree_s: 20,
        requetes: nb,
        rps_sur_la_fenetre: nb / 20,
        iterations_perdues: data.metrics['dropped_iterations{scenario:catalogue}']?.values.count || 0,
        succes: data.metrics.checks.values.passes,
        echecs: data.metrics.checks.values.fails,
        latence_ms: { p50: ms['p(50)'], p95: ms['p(95)'], p99: ms['p(99)'] },
    };
    const json = JSON.stringify(resultat, null, 2) + '\n';
    if (__ENV.PRINT_ONLY === '1') return { stdout: json };
    return { stdout: json, 'preuves/k6-resultats.json': json };
}

