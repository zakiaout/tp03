-- Réservé à une base locale de démonstration.
-- Mot de passe des trois comptes de démo : BiblioTech!Demo2026
BEGIN;

INSERT INTO etudiant (numero_etudiant, nom, prenom, email)
VALUES ('ET123456', 'Dupont', 'Alice', 'alice@example.test'),
       ('ET654321', 'Martin', 'Bob', 'bob@example.test')
ON CONFLICT (numero_etudiant) DO NOTHING;

WITH nouveaux AS (
    INSERT INTO utilisateur (login, password, etudiant_id)
    SELECT 'admin', '$2a$12$JeY8KE0QA5fkOUmAu8Y7xeKLx0EXFeIUu.CqNgWZQ3r4gYF6fFbRq', NULL::bigint
    UNION ALL
    SELECT 'alice', '$2a$12$zQt4NmeZornRCjmua6/lWOuL49666MLWSoW6dIH6/EPB5Sn2vn7Hy', id FROM etudiant WHERE numero_etudiant = 'ET123456'
    UNION ALL
    SELECT 'bob', '$2a$12$5kkksZY/FmbEXWoymoMcjO53Gve7WuzPWtVxQVJK/mU/yGLa667eW', id FROM etudiant WHERE numero_etudiant = 'ET654321'
    ON CONFLICT (login) DO NOTHING
    RETURNING id, login
)
INSERT INTO utilisateur_role (utilisateur_id, role)
SELECT id, CASE WHEN login = 'admin' THEN 'ADMIN' ELSE 'USER' END
FROM nouveaux;

COMMIT;

