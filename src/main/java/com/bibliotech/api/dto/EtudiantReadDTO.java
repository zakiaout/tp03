package com.bibliotech.api.dto;

import com.bibliotech.model.Etudiant;

public record EtudiantReadDTO(Long id, String numeroEtudiant, String nom, String prenom, String email) {
    public static EtudiantReadDTO from(Etudiant etudiant) {
        return new EtudiantReadDTO(etudiant.getId(), etudiant.getNumeroEtudiant(), etudiant.getNom(),
                etudiant.getPrenom(), etudiant.getEmail());
    }
}

