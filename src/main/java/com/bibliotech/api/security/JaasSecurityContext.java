package com.bibliotech.api.security;

import com.bibliotech.model.Role;
import com.bibliotech.security.Identite;
import com.bibliotech.security.UserPrincipal;
import jakarta.ws.rs.core.SecurityContext;
import java.security.Principal;
import java.util.EnumSet;

public record JaasSecurityContext(Identite identite, boolean secure) implements SecurityContext {
    public static Identite identite(SecurityContext contexte) {
        var roles = EnumSet.noneOf(Role.class);
        for (Role role : Role.values()) {
            if (contexte.isUserInRole(role.name())) {
                roles.add(role);
            }
        }
        return new Identite((UserPrincipal) contexte.getUserPrincipal(), roles);
    }

    @Override public Principal getUserPrincipal() { return identite.principal(); }
    @Override public boolean isSecure() { return secure; }
    @Override public String getAuthenticationScheme() { return "Bearer"; }

    @Override
    public boolean isUserInRole(String role) {
        return identite.roles().stream().anyMatch(r -> r.name().equals(role));
    }
}

