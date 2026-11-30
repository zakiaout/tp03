package com.bibliotech.api.dto;

import jakarta.json.bind.annotation.JsonbCreator;
import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.validation.constraints.*;

public record LivrePatchDTO(
        @NotNull @Min(0) @JsonbProperty("exemplairesTotal") Integer exemplairesTotal) {
    @JsonbCreator
    public LivrePatchDTO {}
}

