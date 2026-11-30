package com.bibliotech.persistence;

import com.bibliotech.model.Utilisateur;
import java.util.Optional;

public class UtilisateurRepository {
    private static final String AVEC_RELATIONS = """
            SELECT DISTINCT u FROM Utilisateur u
            LEFT JOIN FETCH u.etudiant LEFT JOIN FETCH u.roles
            """;

    public Optional<Utilisateur> findByLogin(String login) {
        try (var em = JpaUtil.newEntityManager()) {
            return em.createQuery(AVEC_RELATIONS + "WHERE u.login = :login", Utilisateur.class)
                    .setParameter("login", login).getResultList().stream().findFirst();
        }
    }

    public Optional<Utilisateur> findById(Long id) {
        try (var em = JpaUtil.newEntityManager()) {
            return em.createQuery(AVEC_RELATIONS + "WHERE u.id = :id", Utilisateur.class)
                    .setParameter("id", id).getResultList().stream().findFirst();
        }
    }
}

