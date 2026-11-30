package com.bibliotech.api.dto;

import jakarta.json.bind.annotation.JsonbCreator;
import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.validation.constraints.*;

public record EtudiantCreateDTO(
        @NotBlank @Pattern(regexp = "[A-Z]{2}\\d{6}") @JsonbProperty("numeroEtudiant") String numeroEtudiant,
        @NotBlank @Size(max = 100) @JsonbProperty("nom") String nom,
        @NotBlank @Size(max = 100) @JsonbProperty("prenom") String prenom,
        @NotBlank @Email @Size(max = 180) @JsonbProperty("email") String email) {
    @JsonbCreator
    public EtudiantCreateDTO {}
}

