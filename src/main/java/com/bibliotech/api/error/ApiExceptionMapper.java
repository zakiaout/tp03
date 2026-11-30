package com.bibliotech.api.error;

import com.bibliotech.service.*;
import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.sql.SQLException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionMapper.class);

    @Override
    public Response toResponse(Throwable erreur) {
        if (erreur instanceof RessourceIntrouvableException) {
            return ApiErrors.response(404, erreur.getMessage());
        }
        if (erreur instanceof AccesInterditException) {
            return ApiErrors.response(403, erreur.getMessage());
        }
        if (erreur instanceof RegleMetierException) {
            return ApiErrors.response(422, erreur.getMessage());
        }
        if (erreur instanceof LivreIndisponibleException) {
            return ApiErrors.response(409, erreur.getMessage());
        }
        if (erreur instanceof IllegalArgumentException) {
            return ApiErrors.response(400, erreur.getMessage());
        }
        if (erreur instanceof WebApplicationException http && http.getResponse().getStatus() < 500) {
            if (http.getResponse().getStatus() == 401) {
                return ApiErrors.unauthorized();
            }
            int statut = http.getResponse().getStatus();
            return Response.fromResponse(http.getResponse()).header(HttpHeaders.CONTENT_LENGTH, null)
                    .type(MediaType.APPLICATION_JSON_TYPE).entity(ApiErrors.body(statut, null, List.of())).build();
        }
        for (Throwable cause = erreur; cause != null; cause = cause.getCause()) {
            if (cause instanceof OptimisticLockException) {
                return ApiErrors.response(409, "Le stock a changé. Relisez la ressource avant de réessayer.");
            }
            if (cause instanceof SQLException sql && List.of("23505", "23503").contains(sql.getSQLState())) {
                return ApiErrors.response(409, "Conflit avec les données existantes.");
            }
        }
        if (erreur instanceof IllegalStateException && erreur.getCause() == null) {
            return ApiErrors.response(409, erreur.getMessage());
        }
        LOG.atError().addKeyValue("event", "api.internal_error").setCause(erreur).log("Erreur interne de l’API.");
        return ApiErrors.response(500, "Erreur interne.");
    }
}

