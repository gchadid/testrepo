package grupoexito.rappiproductdetails.web.reactive.swaggerconfig;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomiser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;


@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:8084");
        localServer.setDescription("Server URL in Local environment");

        Server devServer = new Server();
        devServer.setUrl("https://wolframio.grupo-exito.com/apiew/api/v1/TNETFXWWYTTXMZCY");
        devServer.setDescription("Server URL in DEV environment");

        Server qaServer = new Server();
        qaServer.setUrl("https://wolframio.grupo-exito.com/apiew/api/v1/GIQAFNJCKFVWCZ");
        qaServer.setDescription("Server URL in QA environment");

        return new OpenAPI().addSecurityItem(new SecurityRequirement().
                        addList("Bearer Authentication"))
                .components(new Components().addSecuritySchemes
                        ("Bearer Authentication", createAPIKeyScheme()))
                .info(new Info().title("Proyecto Rappi Product Details")
                        .description("Api precios para RAPPI")
                        .version("1.0").contact(new Contact().name("Sofka Technologies")
                                .email("comercial@sofka.com.co").url("www.sofka.com.co"))
                        .license(new License().name("")
                                .url("")))
                .servers(List.of(localServer, devServer, qaServer));
    }

    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme().type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer");
    }

//    Para probar swagger en local se debe comentar esta línea
    @Bean
    public OpenApiCustomiser pathCustomizer() {
        return openAPI -> {
            Paths modifiedPaths = new Paths();

            for (Map.Entry<String, PathItem> entry : openAPI.getPaths().entrySet()) {
                String path = entry.getKey();
                PathItem pathItem = entry.getValue();

                if (path.startsWith("/api/v1")) {
                    modifiedPaths.put(path.replace("/api/v1", ""), pathItem);
                } else {
                    modifiedPaths.put(path, pathItem);
                }
            }

            openAPI.setPaths(modifiedPaths);
        };
    }

}