package com.bibliotech.api;

import com.bibliotech.api.dto.LoginRequest;
import com.bibliotech.api.error.ApiErrors;
import com.bibliotech.security.Jaas;
import com.bibliotech.security.TokenStore;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginException;
import java.util.Map;

@Path("/login")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    private final Jaas jaas;

    @Inject
    public AuthResource(Jaas jaas) {
        this.jaas = jaas;
    }

    @POST
    @Operation(summary = "Authentifier un compte et émettre un jeton opaque", security = {})
    @ApiResponse(responseCode = "200", description = "Jeton Bearer émis")
    @ApiResponse(responseCode = "401", description = "Identifiants refusés")
    public Response login(@NotNull @Valid LoginRequest demande) {
        try {
            var identite = jaas.avecMotDePasse(demande.login(), demande.password());
            String token = TokenStore.shared().issue(identite.principal().utilisateurId());
            return Response.ok(Map.of("token", token, "expiresIn", TokenStore.DUREE.toSeconds(),
                    "user", identite.principal().getName())).header("Cache-Control", "no-store").build();
        } catch (FailedLoginException e) {
            return ApiErrors.unauthorized();
        } catch (LoginException e) {
            throw new IllegalStateException("Erreur interne JAAS.", e);
        }
    }
}

