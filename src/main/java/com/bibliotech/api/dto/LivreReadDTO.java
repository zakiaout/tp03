package com.bibliotech.api.dto;

import com.bibliotech.model.Livre;

public record LivreReadDTO(Long id, String titre, String auteur, int anneePublication,
                           int exemplairesTotal, int exemplairesDisponibles) {
    public static LivreReadDTO from(Livre livre) {
        return new LivreReadDTO(livre.getId(), livre.getTitre(), livre.getAuteur(),
                livre.getAnneePublication(), livre.getExemplairesTotal(), livre.getExemplairesDisponibles());
    }
}

