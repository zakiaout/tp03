package com.bibliotech.api;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;

@Path("/params")
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "bibliotechBearer")
public class ParamsResource {
    @GET
    @Path("/query")
    public Map<String, Object> query(@DefaultValue("") @QueryParam("q") String q,
                                     @DefaultValue("10") @QueryParam("limit") int limit) {
        return Map.of("q", q, "limit", limit);
    }

    @GET
    @Path("/path/{id}")
    public Map<String, Object> path(@PathParam("id") long id) {
        return Map.of("id", id);
    }
}

