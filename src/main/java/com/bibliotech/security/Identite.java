package com.bibliotech.security;

import com.bibliotech.model.Role;
import com.bibliotech.service.AccesInterditException;
import javax.security.auth.Subject;
import java.util.Set;
import java.util.stream.Collectors;

public record Identite(UserPrincipal principal, Set<Role> roles) {
    public Identite {
        roles = Set.copyOf(roles);
    }

    public static Identite from(Subject subject) {
        UserPrincipal user = subject.getPrincipals(UserPrincipal.class).stream().findFirst().orElseThrow();
        Set<Role> roles = subject.getPrincipals(RolePrincipal.class).stream()
                .map(RolePrincipal::role).collect(Collectors.toUnmodifiableSet());
        return new Identite(user, roles);
    }

    public boolean admin() {
        return roles.contains(Role.ADMIN);
    }

    public Long etudiantId() {
        return principal.getEtudiantId();
    }

    public void exigerAdmin() {
        if (!admin()) {
            throw new AccesInterditException("Le rôle ADMIN est requis.");
        }
    }

    public void verifierProprietaire(Long etudiantId) {
        if (!admin() && (etudiantId == null || !etudiantId.equals(etudiantId()))) {
            throw new AccesInterditException("Accès réservé au propriétaire de l’emprunt ou à un ADMIN.");
        }
    }
}

