package com.bibliotech.service;

import com.bibliotech.model.Livre;
import com.bibliotech.persistence.EmpruntRepository;
import com.bibliotech.persistence.LivreRepository;
import com.bibliotech.persistence.Tx;
import com.bibliotech.security.Identite;
import jakarta.persistence.EntityManager;
import java.util.List;

public class LivreService {
    private final LivreRepository livres = new LivreRepository();
    private final EmpruntRepository emprunts = new EmpruntRepository();

    public List<Livre> lister(String recherche, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Pagination invalide : page ≥ 0, size entre 1 et 100.");
        }
        return recherche.isBlank() ? livres.findAll(page, size) : livres.rechercher(recherche.trim(), page, size);
    }

    public Livre chercher(long id) {
        return livres.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Livre introuvable."));
    }

    public Livre creer(Livre livre, Identite courant) {
        courant.exigerAdmin();
        return livres.save(livre);
    }

    public Livre modifier(long id, Livre saisie, Identite courant) {
        courant.exigerAdmin();
        return Tx.inTransaction(em -> {
            Livre livre = charger(em, id);
            modifierStock(livre, saisie.getExemplairesTotal());
            livre.setTitre(saisie.getTitre());
            livre.setAuteur(saisie.getAuteur());
            livre.setAnneePublication(saisie.getAnneePublication());
            return livre;
        });
    }

    public Livre modifierStock(long id, int total, Identite courant) {
        courant.exigerAdmin();
        return Tx.inTransaction(em -> {
            Livre livre = charger(em, id);
            modifierStock(livre, total);
            return livre;
        });
    }

    public void supprimer(long id, Identite courant) {
        courant.exigerAdmin();
        Tx.inTransaction(em -> {
            Livre livre = charger(em, id);
            if (emprunts.existePourLivre(em, id)) {
                throw new IllegalStateException("Ce livre est lié à des emprunts.");
            }
            em.remove(livre);
            return null;
        });
    }

    private static Livre charger(EntityManager em, long id) {
        Livre livre = em.find(Livre.class, id);
        if (livre == null) {
            throw new RessourceIntrouvableException("Livre introuvable.");
        }
        return livre;
    }

    private static void modifierStock(Livre livre, int total) {
        int indisponibles = livre.getExemplairesTotal() - livre.getExemplairesDisponibles();
        if (total < indisponibles) {
            throw new RegleMetierException("Le total ne peut être inférieur au nombre d’exemplaires indisponibles.");
        }
        livre.setExemplairesTotal(total);
        livre.setExemplairesDisponibles(total - indisponibles);
    }
}

