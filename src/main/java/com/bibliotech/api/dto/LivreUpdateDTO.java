package com.bibliotech.api.dto;

import jakarta.json.bind.annotation.JsonbCreator;
import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.validation.constraints.*;

public record LivreUpdateDTO(
        @NotBlank @Size(max = 255) @JsonbProperty("titre") String titre,
        @NotBlank @Size(max = 255) @JsonbProperty("auteur") String auteur,
        @Min(1500) @Max(2100) @JsonbProperty("anneePublication") int anneePublication,
        @Min(0) @JsonbProperty("exemplairesTotal") int exemplairesTotal) {
    @JsonbCreator
    public LivreUpdateDTO {}
}

