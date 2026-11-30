package com.bibliotech.persistence;

import com.bibliotech.model.Emprunt;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class EmpruntRepository {
    private static final String AVEC_RELATIONS = """
            SELECT e FROM Emprunt e JOIN FETCH e.livre JOIN FETCH e.etudiant
            """;

    public List<Emprunt> findAll() {
        try (var em = JpaUtil.newEntityManager()) {
            return em.createQuery(AVEC_RELATIONS + " ORDER BY e.id", Emprunt.class).getResultList();
        }
    }

    public List<Emprunt> findPourEtudiant(Long id) {
        try (var em = JpaUtil.newEntityManager()) {
            return em.createQuery(AVEC_RELATIONS + " WHERE e.etudiant.id = :id ORDER BY e.id", Emprunt.class)
                    .setParameter("id", id).getResultList();
        }
    }

    public Optional<Emprunt> findAvecRelations(EntityManager em, Long id) {
        return em.createQuery(AVEC_RELATIONS + " WHERE e.id = :id", Emprunt.class)
                .setParameter("id", id).getResultList().stream().findFirst();
    }

    public boolean existePourLivre(EntityManager em, Long livreId) {
        return !em.createQuery("SELECT e.id FROM Emprunt e WHERE e.livre.id = :id", Long.class)
                .setParameter("id", livreId).setMaxResults(1).getResultList().isEmpty();
    }
}

