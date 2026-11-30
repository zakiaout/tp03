package com.bibliotech.api.error;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ApiErrors {
    private ApiErrors() {}

    public static Response unauthorized() {
        return Response.status(401).header(HttpHeaders.WWW_AUTHENTICATE, "Bearer realm=\"BiblioTech\"")
                .type(MediaType.APPLICATION_JSON_TYPE).entity(body(401, "Authentification requise.", List.of())).build();
    }

    public static Response response(int status, String message) {
        return Response.status(status).type(MediaType.APPLICATION_JSON_TYPE)
                .entity(body(status, message, List.of())).build();
    }

    public static Map<String, Object> body(int status, String message, List<Map<String, String>> violations) {
        var code = Response.Status.fromStatusCode(status);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("status", status);
        payload.put("error", code == null ? (status == 422 ? "Unprocessable Content" : "HTTP " + status)
                : code.getReasonPhrase());
        payload.put("timestamp", Instant.now().toString());
        if (message != null) {
            payload.put("message", message);
        }
        if (!violations.isEmpty()) {
            payload.put("violations", violations);
        }
        return payload;
    }
}

