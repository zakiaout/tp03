package com.bibliotech.api;

import com.bibliotech.api.dto.EtudiantCreateDTO;
import com.bibliotech.api.dto.EtudiantReadDTO;
import com.bibliotech.api.security.JaasSecurityContext;
import com.bibliotech.model.Etudiant;
import com.bibliotech.service.EtudiantService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

@Path("/etudiants")
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "bibliotechBearer")
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"USER", "ADMIN"})
public class EtudiantResource {
    private final EtudiantService service = new EtudiantService();

    @GET
    @Path("/{id}")
    public EtudiantReadDTO get(@PathParam("id") long id, @Context SecurityContext sec) {
        return EtudiantReadDTO.from(service.chercher(id, JaasSecurityContext.identite(sec)));
    }

    @POST
    @RolesAllowed("ADMIN")
    public Response create(@NotNull @Valid EtudiantCreateDTO dto, @Context UriInfo uri, @Context SecurityContext sec) {
        var demande = new Etudiant(dto.numeroEtudiant(), dto.nom(), dto.prenom(), dto.email());
        var etudiant = EtudiantReadDTO.from(service.creer(demande, JaasSecurityContext.identite(sec)));
        return Response.created(uri.getAbsolutePathBuilder().path(etudiant.id().toString()).build())
                .entity(etudiant).build();
    }
}

