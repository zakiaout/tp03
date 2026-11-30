package com.bibliotech.api.security;

import com.bibliotech.api.error.ApiErrors;
import com.bibliotech.security.Jaas;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginException;

@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION)
public class JaasAuthFilter implements ContainerRequestFilter {
    private final Jaas jaas;

    @Inject
    public JaasAuthFilter(Jaas jaas) {
        this.jaas = jaas;
    }

    @Override
    public void filter(ContainerRequestContext contexte) {
        if ("POST".equals(contexte.getMethod()) && "login".equals(contexte.getUriInfo().getPath())) {
            return;
        }
        String authorization = contexte.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            contexte.abortWith(ApiErrors.unauthorized());
            return;
        }
        try {
            var identite = jaas.avecToken(authorization.substring(7));
            contexte.setSecurityContext(new JaasSecurityContext(identite, contexte.getSecurityContext().isSecure()));
        } catch (FailedLoginException e) {
            contexte.abortWith(ApiErrors.unauthorized());
        } catch (LoginException e) {
            throw new IllegalStateException("Erreur interne JAAS.", e);
        }
    }
}

