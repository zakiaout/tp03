package com.bibliotech.api.dto;

import jakarta.json.bind.annotation.JsonbCreator;
import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.validation.constraints.*;

public record EmpruntCreateDTO(
        @NotNull @Positive @JsonbProperty("livreId") Long livreId,
        @NotNull @Positive @JsonbProperty("etudiantId") Long etudiantId,
        @Min(1) @Max(60) @JsonbProperty("dureeJours") int dureeJours) {
    @JsonbCreator
    public EmpruntCreateDTO {}
}

