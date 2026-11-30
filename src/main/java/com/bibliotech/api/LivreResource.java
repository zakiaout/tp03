package com.bibliotech.api;

import com.bibliotech.api.dto.*;
import com.bibliotech.api.security.JaasSecurityContext;
import com.bibliotech.service.LivreService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;

@Path("/livres")
@Produces(MediaType.APPLICATION_JSON)
@SecurityRequirement(name = "bibliotechBearer")
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"USER", "ADMIN"})
public class LivreResource {
    private final LivreService service = new LivreService();

    @GET
    @Operation(summary = "Rechercher et paginer le catalogue")
    @ApiResponse(responseCode = "200", description = "Page de livres")
    @ApiResponse(responseCode = "400", description = "Pagination invalide")
    public List<LivreReadDTO> list(@DefaultValue("") @QueryParam("q") String q,
                                   @DefaultValue("0") @QueryParam("page") int page,
                                   @DefaultValue("20") @QueryParam("size") int size) {
        return service.lister(q, page, size).stream().map(LivreReadDTO::from).toList();
    }

    @GET
    @Path("/{id}")
    @ApiResponse(responseCode = "200", description = "Détail du livre")
    @ApiResponse(responseCode = "404", description = "Livre introuvable")
    public LivreReadDTO get(@PathParam("id") long id) {
        return LivreReadDTO.from(service.chercher(id));
    }

    @POST
    @RolesAllowed("ADMIN")
    @ApiResponse(responseCode = "201", description = "Livre créé",
            headers = @Header(name = "Location", description = "URI du nouveau livre"),
            content = @Content(schema = @Schema(implementation = LivreReadDTO.class)))
    @ApiResponse(responseCode = "400", description = "Requête invalide")
    @ApiResponse(responseCode = "403", description = "ADMIN requis")
    public Response create(@NotNull @Valid LivreCreateDTO dto, @Context UriInfo uri, @Context SecurityContext sec) {
        var livre = LivreReadDTO.from(service.creer(LivreMapper.from(dto), JaasSecurityContext.identite(sec)));
        return Response.created(uri.getAbsolutePathBuilder().path(livre.id().toString()).build())
                .entity(livre).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @ApiResponse(responseCode = "200", description = "Livre mis à jour")
    @ApiResponse(responseCode = "404", description = "Livre introuvable")
    @ApiResponse(responseCode = "422", description = "Total inférieur aux exemplaires indisponibles")
    public LivreReadDTO update(@PathParam("id") long id, @NotNull @Valid LivreUpdateDTO dto,
                                @Context SecurityContext sec) {
        return LivreReadDTO.from(service.modifier(id, LivreMapper.from(dto), JaasSecurityContext.identite(sec)));
    }

    @PATCH
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "Modifier le total d’exemplaires sans changer les autres attributs")
    @ApiResponse(responseCode = "200", description = "Stock mis à jour")
    @ApiResponse(responseCode = "422", description = "Total inférieur aux exemplaires indisponibles")
    public LivreReadDTO patch(@PathParam("id") long id, @NotNull @Valid LivrePatchDTO dto,
                               @Context SecurityContext sec) {
        return LivreReadDTO.from(service.modifierStock(id, dto.exemplairesTotal(), JaasSecurityContext.identite(sec)));
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @ApiResponse(responseCode = "204", description = "Livre supprimé")
    @ApiResponse(responseCode = "404", description = "Livre introuvable")
    @ApiResponse(responseCode = "409", description = "Livre lié à des emprunts")
    public Response delete(@PathParam("id") long id, @Context SecurityContext sec) {
        service.supprimer(id, JaasSecurityContext.identite(sec));
        return Response.noContent().build();
    }
}

