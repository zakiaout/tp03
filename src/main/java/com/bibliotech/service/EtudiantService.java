package com.bibliotech.service;

import com.bibliotech.model.Etudiant;
import com.bibliotech.persistence.EtudiantRepository;
import com.bibliotech.persistence.JpaUtil;
import com.bibliotech.persistence.Tx;
import com.bibliotech.security.Identite;

public class EtudiantService {
    private final EtudiantRepository etudiants = new EtudiantRepository();

    public Etudiant creer(Etudiant etudiant, Identite courant) {
        courant.exigerAdmin();
        return Tx.inTransaction(em -> {
            if (etudiants.numeroExiste(em, etudiant.getNumeroEtudiant())) {
                throw new IllegalStateException("Ce numéro étudiant est déjà utilisé.");
            }
            em.persist(etudiant);
            em.flush();
            return etudiant;
        });
    }

    public Etudiant chercher(long id, Identite courant) {
        courant.verifierProprietaire(id);
        try (var em = JpaUtil.newEntityManager()) {
            return etudiants.findById(em, id)
                    .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable."));
        }
    }
}

