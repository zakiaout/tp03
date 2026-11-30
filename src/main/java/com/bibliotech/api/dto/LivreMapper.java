package com.bibliotech.api.dto;

import com.bibliotech.model.Livre;

public final class LivreMapper {
    private LivreMapper() {}

    public static Livre from(LivreCreateDTO dto) {
        return new Livre.Builder().titre(dto.titre()).auteur(dto.auteur())
                .anneePublication(dto.anneePublication()).exemplairesTotal(dto.exemplairesTotal()).build();
    }

    public static Livre from(LivreUpdateDTO dto) {
        return new Livre.Builder().titre(dto.titre()).auteur(dto.auteur())
                .anneePublication(dto.anneePublication()).exemplairesTotal(dto.exemplairesTotal()).build();
    }
}

