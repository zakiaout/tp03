package com.bibliotech.security;

import com.bibliotech.model.Role;
import java.security.Principal;

public record RolePrincipal(Role role) implements Principal {
    @Override
    public String getName() { return role.name(); }
}

