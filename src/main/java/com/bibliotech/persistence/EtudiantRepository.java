package com.bibliotech.persistence;

import com.bibliotech.model.Etudiant;
import jakarta.persistence.EntityManager;
import java.util.Optional;

public class EtudiantRepository {
    public Optional<Etudiant> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Etudiant.class, id));
    }

    public boolean numeroExiste(EntityManager em, String numero) {
        return !em.createQuery("SELECT e.id FROM Etudiant e WHERE e.numeroEtudiant = :numero", Long.class)
                .setParameter("numero", numero).setMaxResults(1).getResultList().isEmpty();
    }
}

