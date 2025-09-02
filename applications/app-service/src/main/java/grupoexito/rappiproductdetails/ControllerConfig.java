package grupoexito.rappiproductdetails;

import grupoexito.rappiproductdetails.controller.ManagePricesOnlineController;
import grupoexito.rappiproductdetails.controller.SearchProductsController;
import grupoexito.rappiproductdetails.controller.TraceabilitySender;
import grupoexito.rappiproductdetails.domain.common.CustomEventsGateway;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceCoreMongoRepository;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceDataRedisRepository;
import lombok.extern.java.Log;
import org.reactivecommons.utils.ObjectMapper;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Log
public class ControllerConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapperImp();
    }


    @Bean
    public TraceabilitySender traceabilitySender(CustomEventsGateway customEventsGateway,
                                                 @Value("${spring.application.name}") String integrationName,
                                                 @Value("${domain.name}") String domainName) {

        return new TraceabilitySender(customEventsGateway, integrationName, domainName);
    }

    @Bean
    public SearchProductsController searchProductsController(TraceabilitySender traceabilitySender,
                                                             PriceCoreMongoRepository priceCoreMongoRepository,
                                                             @Autowired(required = false) PriceDataRedisRepository priceDataRedisRepository,
                                                             @Value("${redis.response.timeout.millis}") Integer redisResponseTimeOut,
                                                             @Value("${use.redis.caching}") Boolean redisUseCaching) {

        return new SearchProductsController(traceabilitySender, priceCoreMongoRepository, priceDataRedisRepository, redisResponseTimeOut, redisUseCaching);
    }

    @Bean
    public ManagePricesOnlineController managePricesOnlineController(TraceabilitySender traceabilitySender,
                                                                     @Autowired(required = false) PriceDataRedisRepository priceDataRedisRepository,
                                                                     @Value("${redis.response.timeout.millis}") Integer redisResponseTimeOut,
                                                                     @Value("${use.redis.caching}") Boolean redisUseCaching) {
        return new ManagePricesOnlineController(traceabilitySender, priceDataRedisRepository, redisResponseTimeOut, redisUseCaching);
    }

}
