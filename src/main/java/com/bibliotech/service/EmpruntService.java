package com.bibliotech.service;

import com.bibliotech.model.Emprunt;
import com.bibliotech.model.Livre;
import com.bibliotech.persistence.EmpruntRepository;
import com.bibliotech.persistence.EtudiantRepository;
import com.bibliotech.persistence.JpaUtil;
import com.bibliotech.persistence.Tx;
import com.bibliotech.security.Identite;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;

public class EmpruntService {
    private final EmpruntRepository emprunts = new EmpruntRepository();
    private final EtudiantRepository etudiants = new EtudiantRepository();

    public Long enregistrerEmprunt(Long livreId, Long etudiantId, int dureeJours, Identite courant) {
        courant.verifierProprietaire(etudiantId);
        if (dureeJours < 1 || dureeJours > 60) {
            throw new IllegalArgumentException("La durée doit être comprise entre 1 et 60 jours.");
        }
        return Tx.inTransaction(em -> {
            Livre livre = em.find(Livre.class, livreId);
            if (livre == null) {
                throw new RessourceIntrouvableException("Livre introuvable.");
            }
            var etudiant = etudiants.findById(em, etudiantId)
                    .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable."));
            if (livre.getExemplairesDisponibles() == 0) {
                throw new LivreIndisponibleException(livreId);
            }
            livre.setExemplairesDisponibles(livre.getExemplairesDisponibles() - 1);
            var date = LocalDate.now();
            var emprunt = new Emprunt(livre, etudiant, date, date.plusDays(dureeJours));
            em.persist(emprunt);
            em.flush();
            return emprunt.getId();
        });
    }

    public Emprunt enregistrerRetour(long id, Identite courant) {
        return Tx.inTransaction(em -> {
            Emprunt emprunt = chargerAutorise(em, id, courant);
            if (emprunt.getStatut() == Emprunt.Statut.RENDU || emprunt.getDateRetourEffective() != null) {
                throw new IllegalStateException("Cet emprunt est déjà rendu.");
            }
            emprunt.setDateRetourEffective(LocalDate.now());
            emprunt.setStatut(Emprunt.Statut.RENDU);
            Livre livre = emprunt.getLivre();
            livre.setExemplairesDisponibles(livre.getExemplairesDisponibles() + 1);
            return emprunt;
        });
    }

    public List<Emprunt> lister(Identite courant) {
        return courant.admin() ? emprunts.findAll() : emprunts.findPourEtudiant(courant.etudiantId());
    }

    public Emprunt chercher(long id, Identite courant) {
        try (var em = JpaUtil.newEntityManager()) {
            return chargerAutorise(em, id, courant);
        }
    }

    private Emprunt chargerAutorise(EntityManager em, long id, Identite courant) {
        Emprunt emprunt = emprunts.findAvecRelations(em, id)
                .orElseThrow(() -> new RessourceIntrouvableException("Emprunt introuvable."));
        courant.verifierProprietaire(emprunt.getEtudiant().getId());
        return emprunt;
    }
}

