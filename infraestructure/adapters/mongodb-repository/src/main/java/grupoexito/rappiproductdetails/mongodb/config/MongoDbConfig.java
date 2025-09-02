package grupoexito.rappiproductdetails.mongodb.config;

import com.mongodb.ConnectionString;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.mongo.MongoProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.SimpleReactiveMongoDatabaseFactory;

@Configuration
public class MongoDbConfig {

    @Primary
    @Bean(name = "integrationProperties")
    @ConfigurationProperties(prefix = "spring.data.mongodb.integration")
    public MongoProperties getIntegrationProperties() {
        return new MongoProperties();
    }

    @Bean("integrationConnectionString")
    public ConnectionString integrationConnectionString(@Qualifier("integrationProperties") MongoProperties mongoProperties){
        return new ConnectionString(mongoProperties.getUri());
    }

    @Primary
    @Bean("integrationDatabaseFactory")
    public ReactiveMongoDatabaseFactory integrationDatabaseFactory(
            @Qualifier("integrationConnectionString") ConnectionString connectionString
    ) {
        return new SimpleReactiveMongoDatabaseFactory(connectionString);
    }

    @Primary
    @Bean(name = "integrationMongoTemplate")
    public ReactiveMongoTemplate integrationReactiveMongoTemplate(
            @Qualifier("integrationDatabaseFactory") ReactiveMongoDatabaseFactory databaseFactory
    ){
        return new ReactiveMongoTemplate(databaseFactory);
    }

}
