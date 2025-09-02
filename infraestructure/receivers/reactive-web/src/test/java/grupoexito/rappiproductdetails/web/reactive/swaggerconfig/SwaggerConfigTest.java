package grupoexito.rappiproductdetails.web.reactive.swaggerconfig;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.servers.Server;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@RunWith(MockitoJUnitRunner.class)
public class SwaggerConfigTest {
    @InjectMocks
    private SwaggerConfig openAPI;

    @Test
    public void testOpenAPIConfiguration() {


        Server localServer = openAPI.openAPI().getServers().get(0);
        assertEquals("http://localhost:8084", localServer.getUrl());
        assertEquals("Server URL in Local environment", localServer.getDescription());

        Server devServer = openAPI.openAPI().getServers().get(1);
        assertEquals("https://wolframio.grupo-exito.com/apiew/api/v1/TNETFXWWYTTXMZCY", devServer.getUrl());
        assertEquals("Server URL in DEV environment", devServer.getDescription());

        Server qaServer = openAPI.openAPI().getServers().get(2);
        assertEquals("https://wolframio.grupo-exito.com/apiew/api/v1/GIQAFNJCKFVWCZ", qaServer.getUrl());
        assertEquals("Server URL in QA environment", qaServer.getDescription());


        assertNotNull(openAPI.openAPI().getComponents().getSecuritySchemes());
        assertEquals("bearer", openAPI.openAPI().getComponents().getSecuritySchemes().get("Bearer Authentication").getScheme());


        assertEquals("Proyecto Rappi Product Details", openAPI.openAPI().getInfo().getTitle());
        assertEquals("Api precios para RAPPI", openAPI.openAPI().getInfo().getDescription());
        assertEquals("1.0", openAPI.openAPI().getInfo().getVersion());
        assertEquals("Sofka Technologies", openAPI.openAPI().getInfo().getContact().getName());
        assertEquals("comercial@sofka.com.co", openAPI.openAPI().getInfo().getContact().getEmail());
        assertEquals("www.sofka.com.co", openAPI.openAPI().getInfo().getContact().getUrl());
    }

    @Test
    public void testPathCustomizer() {

        OpenAPI openAPI = new OpenAPI();
        Paths initialPaths = new Paths();
        initialPaths.addPathItem("/api/v1/endpoint1", new PathItem());
        initialPaths.addPathItem("/api/v1/endpoint2", new PathItem());
        openAPI.setPaths(initialPaths);


        SwaggerConfig swaggerConfig = new SwaggerConfig();
        swaggerConfig.pathCustomizer().customise(openAPI);

        Paths modifiedPaths = openAPI.getPaths();
        assert modifiedPaths.containsKey("/endpoint1");
        assert modifiedPaths.containsKey("/endpoint2");
        assert !modifiedPaths.containsKey("/api/v1/endpoint1");
        assert !modifiedPaths.containsKey("/api/v1/endpoint2");
    }
}