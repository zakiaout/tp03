# BiblioTech — Backend REST sécurisé

API JSON de gestion des livres, des emprunts et des profils étudiants. Le projet reprend le modèle PostgreSQL et la persistance JPA/Hibernate du TP précédent. Il utilise Jakarta REST, JSON-B, Bean Validation et JAAS.

## Installation et déploiement

**Prérequis** · JDK 21, Maven 3.9+, Tomcat 10.1 et une base PostgreSQL contenant le schéma BiblioTech JDBC. Pour partir d’une base de recette vide, charger le [schéma de référence TP JDBC](sql/00-schema-reference.sql) avant la migration. Il crée les trois tables métier et les données de démonstration d’origine.

1. Ouvrir le `pom.xml` comme projet Maven dans IntelliJ IDEA et choisir le JDK 21.
2. Appliquer [la migration TP03](sql/01-migration-tp03.sql) à la base BiblioTech. Elle ajoute la version des livres et les tables de comptes. Pour la recette locale, appliquer aussi [le jeu de démonstration](sql/02-seed-demo.sql).

   ```sh
   psql -h localhost -U postgres -d bibliotech -v ON_ERROR_STOP=1 -f sql/01-migration-tp03.sql
   psql -h localhost -U postgres -d bibliotech -v ON_ERROR_STOP=1 -f sql/02-seed-demo.sql
   ```

   Adapter `bibliotech` au nom réel de la base. Le jeu de démonstration fournit `admin`, `alice` et `bob`, avec le mot de passe local `BiblioTech!Demo2026`. Les mots de passe de ces comptes de recette sont connus et le seed est réservé aux bases de test.

3. Construire le WAR et exécuter tous les tests.

   ```sh
   mvn clean verify
   ```

4. Déployer `target/bibliotech.war` dans Tomcat avec le contexte `/bibliotech`. Exemple avec PowerShell 7. Si Tomcat est lancé par IntelliJ, définir les mêmes variables dans sa configuration d’exécution.

   ```powershell
   $env:JAVA_HOME = 'C:\chemin\vers\jdk-21'
   $tomcat = 'C:\chemin\vers\apache-tomcat-10.1'
   $env:DB_URL = 'jdbc:postgresql://localhost:5432/bibliotech'
   $env:DB_USER = 'postgres'
   $env:DB_PASSWORD = Read-Host 'Mot de passe PostgreSQL' -MaskInput
   Copy-Item target/bibliotech.war -Destination (Join-Path $tomcat 'webapps')
   & (Join-Path $tomcat 'bin/catalina.bat') run
   ```

5. Exécuter les requêtes de [la recette HTTP](recette/bibliotech.http) dans l’ordre avec IntelliJ HTTP Client. Ajuster `aliceId` et `bobId` si les identifiants de la base diffèrent. Les deux premières requêtes mémorisent les jetons nécessaires aux suivantes. La [spécification OpenAPI 3](preuves/openapi.json) est également accessible via `GET /bibliotech/api/openapi.json` avec un jeton valide.

## Architecture et arborescence

Les ressources JAX-RS traduisent HTTP en appels métier et répondent avec des DTO. Les services appliquent les règles d’autorisation, gèrent le stock et délimitent les transactions. Les repositories encapsulent JPQL et les accès JPA. Les relations nécessaires aux DTO d’emprunt sont chargées par jointure avant la fermeture du contexte.

```text
.
├── pom.xml
├── README.md
├── sql/
│   ├── 00-schema-reference.sql
│   ├── 01-migration-tp03.sql
│   └── 02-seed-demo.sql
├── recette/
│   ├── bibliotech.http
│   └── catalogue.k6.js
├── preuves/
│   ├── jaas-demarrage.jsonl
│   ├── k6-resultats.json
│   ├── openapi.json
│   ├── recette-http.json
│   └── validation-rest.png
└── src/
    ├── main/
    │   ├── java/com/bibliotech/
    │   │   ├── api/
    │   │   │   ├── JerseyConfig.java et ressources JAX-RS
    │   │   │   ├── dto/        Contrats d’entrée et de sortie
    │   │   │   ├── error/      Réponses d’erreur JSON
    │   │   │   └── security/   Filtre et contexte de sécurité HTTP
    │   │   ├── model/          Livre, Emprunt, Etudiant, Utilisateur et Role
    │   │   ├── persistence/    Repositories, JpaUtil, JpaLifecycle et Tx
    │   │   ├── security/       JAAS, principals, BCrypt et TokenStore
    │   │   └── service/        Autorisations et opérations métier
    │   ├── resources/          persistence.xml, jaas.conf et logback.xml
    │   └── webapp/WEB-INF/web.xml
    └── test/
        ├── java/com/bibliotech/   Tests JAAS, services, repositories et API
        └── resources/            Unité de persistance H2 et configuration Mockito
```

Le [détail de l’arborescence](ARBORESCENCE.txt) répertorie tous les fichiers sources.

**Choix JAX-RS.** Jersey est l’implémentation de référence et son intégration Servlet permet de déployer le WAR dans le Tomcat 10.1 utilisé précédemment. HK2 assure l’injection et Yasson fournit JSON-B. RESTEasy serait un choix naturel pour un déploiement sur WildFly, où le serveur le fournit déjà.

**Comptes et étudiants.** `Utilisateur` porte le login, le hash BCrypt, l’état du compte et les rôles. `Etudiant` représente le profil et l’historique d’emprunts. La relation facultative permet à un bibliothécaire d’avoir un compte ADMIN sans profil étudiant et permet de retirer l’accès à un compte tout en conservant les données métier.

**Builder Livre.** Le mapper JAX-RS utilise un Builder aux méthodes nommées pour distinguer les valeurs numériques et initialiser le stock à la construction. Le DTO reste immuable et la construction fixe un état cohérent. L’entité reste mutable pour JPA. Le Builder ajoute du code pour quatre champs simples. Un constructeur suffit dans un modèle stable de cette taille. Pour de nombreux DTO, MapStruct peut générer les mappings à la compilation et réduire cette répétition.

## Routes et sécurité

| Routes sous `/api` | Accès | Succès |
| --- | --- | --- |
| `POST /login` | Public | 200, jeton et durée |
| `GET /helloWorld`, `GET /params/query`, `GET /params/path/{id}` | Jeton | 200 |
| `GET /livres`, `GET /livres/{id}` | USER ou ADMIN | 200 |
| `POST /livres`, `PUT /livres/{id}`, `PATCH /livres/{id}`, `DELETE /livres/{id}` | ADMIN | 201 + Location, 200, 200, 204 |
| `GET /emprunts`, `GET /emprunts/{id}` | USER pour ses emprunts, ADMIN pour tous | 200 |
| `POST /emprunts`, `POST /emprunts/{id}/retour` | USER pour lui-même, ADMIN pour tous | 201 + Location, 200 |
| `GET /etudiants/{id}`, `POST /etudiants` | Lecture du profil propre ou ADMIN, création ADMIN | 200, 201 + Location |

Le catalogue accepte `q`, `page` à partir de zéro et `size` de 1 à 100. `PATCH` modifie le total d’exemplaires et retourne l’état mis à jour en **200**. La réduction du total sous le nombre d’exemplaires indisponibles produit un **422**. Les erreurs de validation, d’accès, de ressource inconnue et de concurrence ont le même format JSON avec `status`, `error`, `timestamp` et, si nécessaire, `violations`.

1. `POST /api/login` appelle `BiblioTechLogin`. `DbLoginModule` lit les callbacks, vérifie BCrypt et ajoute au `Subject` un `UserPrincipal` et ses `RolePrincipal`.
2. `TokenStore` émet un UUID opaque associé à l’identifiant du compte et à une expiration d’une heure. La réponse de login porte `Cache-Control: no-store`.
3. Le client envoie `Authorization: Bearer …` à chaque requête. `TokenLoginModule` valide le jeton, recharge le compte et ses rôles, puis le filtre installe le `SecurityContext`. Les services vérifient aussi les autorisations métier. Le serveur n’ouvre pas de session HTTP.

Le [journal JSON de démarrage](preuves/jaas-demarrage.jsonl) confirme que `jaas.conf` et ses deux entrées sont chargés. En déploiement, transporter les jetons sur HTTPS et réserver le seed aux bases de recette.

## Tests et preuves

- `mvn test` exécute les huit tests unitaires via Surefire. `mvn verify` ajoute huit tests d’intégration via Failsafe pour la pagination, la concurrence sur H2 et l’API HTTP avec REST-Assured.
- La [recette HTTP sur Tomcat et PostgreSQL](preuves/recette-http.json) couvre les réponses 200, 201, 204, 400, 401, 403, 404 et 409. Le 500 JSON est vérifié par un défaut synthétique dans une ressource de test absente du WAR.
- Le [script de charge](recette/catalogue.k6.js) cible **100 requêtes par seconde** sur `GET /api/livres` pendant 20 secondes. La connexion et la mise en température s’effectuent avant la mesure. Les [résultats bruts](preuves/k6-resultats.json) isolent les requêtes catalogue.

**Mesure locale sur Tomcat 10.1.62 et PostgreSQL 16.** 2 001 réponses HTTP 200, 100,05 requêtes/s sur la fenêtre de charge et 0 itération perdue. p50 3,12 ms, p95 7,27 ms, p99 14,72 ms. Environnement de mesure · Tomcat, PostgreSQL et k6 dans un réseau Docker de recette dédié.

![Résultats de la recette HTTP et de la mesure à 100 requêtes par seconde](preuves/validation-rest.png)

Pour rejouer le test local avec k6, utiliser un compte du seed et régler `API_URL` si le port ou le contexte diffère.

```powershell
$env:LOGIN = 'alice'
$env:PASSWORD = Read-Host 'Mot de passe de démonstration' -MaskInput
k6 run recette/catalogue.k6.js
```

## Problèmes rencontrés et solutions

**Chemin REST doublé lors des tests.** Grizzly applique `@ApplicationPath("/api")` sur son URL de montage. Fournir aussi `/api` à la fabrique produisait un chemin doublé et des 404. Le conteneur de test démarre à la racine et REST-Assured appelle `/api`.

**Identité injectée par Jersey.** Jersey injecte un proxy de SecurityContext dans les méthodes de ressource. L’identité est reconstruite via getUserPrincipal() et isUserInRole() en utilisant le contrat Jakarta REST.

**JSON mal formé.** Jersey signale l’échec de désérialisation comme une erreur de traitement. Un intercepteur limité à la lecture du corps la convertit en 400 avant l’appel au service.

**Chargement différé des associations.** Un DTO d’emprunt lit le titre du livre et le numéro étudiant. Ces données sont chargées avec des jointures ciblées. Le catalogue exécute des lectures paginées et triées par titre puis identifiant.

**Délai et refus de connexion sous charge.** Le pool interne Hibernate a atteint sa taille maximale lors de la première mesure. PostgreSQL utilise HikariCP avec un pool borné et une attente de connexion de cinq secondes. Le scénario k6 prévoit une mise en température séparée de la mesure.

**Écritures concurrentes.** Deux transactions peuvent partir du même état du stock. `@Version` impose de vérifier la version sur l’UPDATE. Les conflits sont convertis en 409 et l’emprunt ou le retour est annulé avec le reste de la transaction.

**Erreur interne renvoyée par le conteneur.** Une exception non traitée peut produire une page HTML de diagnostic. Le mapper global journalise l’erreur côté serveur avec Logback JSON et retourne une réponse 500 JSON générique. Un test HTTP provoque une exception dans une ressource réservée aux tests et vérifie la réponse.

## Questions de réflexion

### 1.1 — Découverte de ResourceConfig

Au démarrage, Tomcat charge le `ServletContainerInitializer` fourni par `jersey-container-servlet`. Jersey découvre la classe d’application `JerseyConfig` et enregistre son conteneur sous `/api/*` selon `@ApplicationPath`. Supprimer l’annotation retire ce mapping automatique. Il faudrait déclarer explicitement le mapping pour conserver la même URL. [Guide Jersey](https://eclipse-ee4j.github.io/jersey.github.io/documentation/latest31x/user-guide.html)

### 1.2 — Rôle de jersey-hk2

Le module Servlet connecte Jersey à Tomcat. HK2 fournit à Jersey l’implémentation d’injection utilisée pour créer les composants et injecter notamment le service JAAS dans les ressources et le filtre. Quarkus utilise CDI avec ArC. Une application Spring Boot emploie généralement le contexte Spring ou son intégration Jersey si elle conserve JAX-RS.

### 2.1 — DTO et entités

Les DTO limitent les données exposées et les attributs modifiables. Ils évitent la sérialisation accidentelle de l’identifiant de version, des relations et du hash de mot de passe. Ils matérialisent les valeurs avant la sérialisation afin d’éviter un chargement LAZY tardif. Ils stabilisent le contrat HTTP indépendamment des changements de mapping et de schéma.

### 2.2 — Idempotence de PUT et PATCH

PUT est idempotent au sens HTTP. La répétition de la même représentation laisse le même état demandé. PATCH peut être idempotent au niveau d’une opération particulière, comme affecter un total fixe, mais le verbe ne le garantit pas. Une opération d’incrément serait différente à chaque répétition. Après un timeout sans réponse, un intermédiaire peut rejouer un PUT selon sa politique de reprise. Il ne doit pas rejouer automatiquement une requête non idempotente. [RFC 9110 §9.2.2](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.2.2)

### 2.3 — Création et Location

Le code 201 signifie qu’une ressource a été créée. `Location` donne son URI canonique au client, qui peut ensuite la consulter ou la référencer. Uniformiser les écritures en 200 ferait perdre la distinction entre création, modification et suppression sans contenu et casserait les clients qui s’appuient sur ces statuts ou sur `Location`.

### 3.1 — Existence d’un livre

Les contraintes déclaratives du DTO valident la présence et la forme de `livreId`. L’existence du livre est une règle métier vérifiée par le service via la persistance, dans la transaction de l’emprunt. Cette frontière permet de traiter l’absence en 404 et de vérifier le stock dans la même opération.

### 4.1 — 401 et 403

Une consultation du catalogue sans jeton valide reçoit 401 et un challenge Bearer. Le client peut se reconnecter puis réessayer. Alice authentifiée qui tente de créer un livre reçoit 403 parce qu’elle n’a pas le rôle ADMIN. Réessayer avec la même identité ne résout pas ce refus.

### 5.1 — Jetons en mémoire et stateless

L’API ne maintient aucune session HTTP, mais la liste des jetons est un état serveur. Avec trois Tomcat derrière un répartiteur, il faut affinité ou stockage partagé pour qu’un même jeton fonctionne partout. Un stockage partagé permet une révocation immédiate en retirant l’entrée. La table en mémoire reste simple à comprendre et à tester sur une seule instance et se vide au redémarrage.

### 5.2 — Subject, Principal et SecurityContext

`Subject` est l’objet JAAS qui regroupe les identités et rôles. `Principal` est l’interface Java standard qu’implémentent les classes du projet `UserPrincipal` et `RolePrincipal`. `SecurityContext` est l’interface Jakarta REST. L’adaptateur `JaasSecurityContext` présente à JAX-RS l’identité établie par JAAS.

### 6.1 — Propriété dans le service

La règle « emprunter pour soi » appartient au cas d’usage métier. La placer dans le service garantit qu’elle s’applique aussi à un appel interne qui ne passe pas par HTTP. Elle se teste directement sans démarrer un conteneur. La ressource conserve son rôle d’adaptation HTTP.

### 6.2 — Mise à jour perdue

Avec un stock disponible de 2, T1 et T2 lisent 2 et calculent 3 pour deux retours distincts. Si les deux écrivent 3, le stock final devrait pourtant être 4. Avec `@Version`, T1 modifie le stock et la version. L’UPDATE de T2 cible l’ancienne version et ne touche aucune ligne. JPA signale une `OptimisticLockException`, éventuellement enveloppée à la validation. La transaction de T2 est annulée et l’API retourne 409.

### 6.3 — Défense en profondeur

`@RolesAllowed("ADMIN")` bloque un USER à l’entrée HTTP quand le contrôle de rôles Jersey est actif. Le service vérifie une seconde fois l’autorisation. Cela protège aussi les appels directs, d’autres points d’entrée et les régressions de configuration du transport.

### 8.1 — Apport de REST-Assured

REST-Assured passe par une véritable requête HTTP. Il vérifie le routage et les verbes, la désérialisation JSON-B et Bean Validation, puis l’enchaînement des filtres JAAS, des rôles et des mappers. Il contrôle également le statut, le JSON et les en-têtes comme `Location` ou `WWW-Authenticate`.

### 9.1 — Surefire et Failsafe

Surefire fournit un retour rapide lors de `mvn test`. Les tests d’intégration valident plusieurs couches ensemble, démarrent un serveur ou une base et sont plus coûteux. Failsafe les lance en `integration-test` et vérifie leur résultat dans `verify`, laissant les phases de nettoyage s’exécuter. Mélanger les deux dans la phase `test` rend les boucles de développement plus lentes et peut interrompre le nettoyage.

### Bonus B.1 — Exemption du login

Un test par préfixe couvrirait aussi des chemins voisins que l’on n’a pas déclarés publics. Le filtre autorise uniquement la combinaison exacte **POST** et **login**, et traite les autres routes comme protégées. Un test HTTP vérifie qu’un chemin de test du même préfixe reste soumis au jeton.

### Bonus B.2 — Journalisation d’Authorization

Le bearer donne accès au compte tant qu’il reste valide. Le journaliser en clair l’expose à toute personne ou service autorisé à consulter les logs. Dans un système partagé, cela augmente le risque d’accès non autorisé aux données personnelles et peut relever de la gestion d’un incident de confidentialité. Les logs conservent des événements et des métadonnées de diagnostic sans valeur de jeton ni mot de passe.
