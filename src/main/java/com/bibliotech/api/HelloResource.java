package com.bibliotech.api;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.time.Instant;
import java.util.Map;

@Path("/helloWorld")
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "bibliotechBearer")
public class HelloResource {
    @GET
    public Map<String, String> hello() {
        return Map.of("message", "Hello REST World !", "timestamp", Instant.now().toString());
    }
}

