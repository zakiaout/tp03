package com.bibliotech.api;

import com.bibliotech.api.dto.EmpruntCreateDTO;
import com.bibliotech.api.dto.EmpruntReadDTO;
import com.bibliotech.api.security.JaasSecurityContext;
import com.bibliotech.service.EmpruntService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.headers.Header;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;

@Path("/emprunts")
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "bibliotechBearer")
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"USER", "ADMIN"})
public class EmpruntResource {
    private final EmpruntService service = new EmpruntService();

    @GET
    public List<EmpruntReadDTO> list(@Context SecurityContext sec) {
        return service.lister(JaasSecurityContext.identite(sec)).stream().map(EmpruntReadDTO::from).toList();
    }

    @GET
    @Path("/{id}")
    public EmpruntReadDTO get(@PathParam("id") long id, @Context SecurityContext sec) {
        return EmpruntReadDTO.from(service.chercher(id, JaasSecurityContext.identite(sec)));
    }

    @POST
    @ApiResponse(responseCode = "201", description = "Emprunt enregistré",
            headers = @Header(name = "Location", description = "URI du nouvel emprunt"))
    @ApiResponse(responseCode = "403", description = "Emprunt pour autrui interdit")
    @ApiResponse(responseCode = "409", description = "Livre indisponible ou stock modifié")
    public Response create(@NotNull @Valid EmpruntCreateDTO dto, @Context UriInfo uri,
                           @Context SecurityContext sec) {
        var id = service.enregistrerEmprunt(dto.livreId(), dto.etudiantId(), dto.dureeJours(),
                JaasSecurityContext.identite(sec));
        return Response.created(uri.getAbsolutePathBuilder().path(id.toString()).build()).build();
    }

    @POST
    @Path("/{id}/retour")
    @ApiResponse(responseCode = "200", description = "Retour enregistré")
    @ApiResponse(responseCode = "403", description = "Emprunt d’un autre étudiant")
    @ApiResponse(responseCode = "409", description = "Emprunt déjà rendu ou stock modifié")
    public EmpruntReadDTO retour(@PathParam("id") long id, @Context SecurityContext sec) {
        return EmpruntReadDTO.from(service.enregistrerRetour(id, JaasSecurityContext.identite(sec)));
    }
}

