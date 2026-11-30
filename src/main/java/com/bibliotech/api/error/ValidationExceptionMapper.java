package com.bibliotech.api.error;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;
import org.slf4j.LoggerFactory;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    @Override
    public Response toResponse(ConstraintViolationException ex) {
        for (var violation : ex.getConstraintViolations()) {
            for (var node : violation.getPropertyPath()) {
                if (node.getKind() == ElementKind.RETURN_VALUE) {
                    LoggerFactory.getLogger(ValidationExceptionMapper.class).error("Validation de sortie en échec.");
                    return ApiErrors.response(500, "Erreur interne.");
                }
            }
        }
        var champs = ex.getConstraintViolations().stream().map(violation -> {
            String chemin = violation.getPropertyPath().toString();
            return Map.of("field", chemin.substring(chemin.lastIndexOf('.') + 1), "error", violation.getMessage());
        }).toList();
        return Response.status(400).type(MediaType.APPLICATION_JSON_TYPE)
                .entity(ApiErrors.body(400, "Requête invalide.", champs)).build();
    }
}

