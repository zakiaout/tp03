package com.bibliotech.api.dto;

import com.bibliotech.model.Emprunt;
import jakarta.json.bind.annotation.JsonbNillable;
import java.time.LocalDate;

@JsonbNillable
public record EmpruntReadDTO(Long id, Long livreId, String livreTitre,
                             Long etudiantId, String etudiantNumero, LocalDate dateEmprunt,
                             LocalDate dateRetourPrevue, LocalDate dateRetourEffective, String statut) {
    public static EmpruntReadDTO from(Emprunt emprunt) {
        var livre = emprunt.getLivre();
        var etudiant = emprunt.getEtudiant();
        return new EmpruntReadDTO(emprunt.getId(), livre.getId(), livre.getTitre(),
                etudiant.getId(), etudiant.getNumeroEtudiant(), emprunt.getDateEmprunt(),
                emprunt.getDateRetourPrevue(), emprunt.getDateRetourEffective(), emprunt.getStatut().name());
    }
}

