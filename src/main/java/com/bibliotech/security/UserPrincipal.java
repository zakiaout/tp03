package com.bibliotech.security;

import java.security.Principal;

public record UserPrincipal(String login, Long utilisateurId, Long etudiantId) implements Principal {
    @Override
    public String getName() { return login; }
    public Long getEtudiantId() { return etudiantId; }
}

