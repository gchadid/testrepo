package grupoexito.rappiproductdetails.mongodb.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@Configuration
@EnableReactiveMongoRepositories(
        basePackages = { "grupoexito.rappiproductdetails.mongodb.products" },
        reactiveMongoTemplateRef = "integrationMongoTemplate"
)
public class IntegrationDatabaseConfig {
}
