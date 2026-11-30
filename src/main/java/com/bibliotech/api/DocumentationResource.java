package com.bibliotech.api;

import io.swagger.v3.jaxrs2.integration.resources.BaseOpenApiResource;
import io.swagger.v3.oas.integration.SwaggerConfiguration;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.servlet.ServletConfig;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import java.util.Set;

@Path("/openapi.json")
@Produces(MediaType.APPLICATION_JSON)
public class DocumentationResource extends BaseOpenApiResource {
    public DocumentationResource() {
        var api = new OpenAPI().info(new Info().title("BiblioTech API").version("1.0.0"))
                .servers(List.of(new Server().url("/bibliotech")))
                .components(new Components().addSecuritySchemes("bibliotechBearer",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer")
                                .description("Jeton opaque émis par POST /api/login.")));
        setOpenApiConfiguration(new SwaggerConfiguration().openAPI(api).resourceClasses(Set.of(
                AuthResource.class.getName(), LivreResource.class.getName(), EmpruntResource.class.getName(),
                EtudiantResource.class.getName(), HelloResource.class.getName(), ParamsResource.class.getName()))
                .readAllResources(true));
    }

    @GET
    public Response openapi(@Context HttpHeaders headers, @Context ServletConfig config,
                            @Context Application application, @Context UriInfo uri) throws Exception {
        return getOpenApi(headers, config, application, uri, "json");
    }
}

