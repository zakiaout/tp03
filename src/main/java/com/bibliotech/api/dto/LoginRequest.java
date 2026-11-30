package com.bibliotech.api.dto;

import jakarta.json.bind.annotation.JsonbCreator;
import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.validation.constraints.*;

public record LoginRequest(
        @NotBlank @Size(max = 64) @JsonbProperty("login") String login,
        @NotBlank @Size(max = 72) @JsonbProperty("password") String password) {
    @JsonbCreator
    public LoginRequest {}
}

