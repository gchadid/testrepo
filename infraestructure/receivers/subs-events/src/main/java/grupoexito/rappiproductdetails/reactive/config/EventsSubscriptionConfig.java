package grupoexito.rappiproductdetails.reactive.config;

import grupoexito.rappiproductdetails.controller.ManagePricesOnlineController;
import grupoexito.rappiproductdetails.reactive.config.annotations.CustomEnableMessageListeners;
import grupoexito.rappiproductdetails.reactive.dto.prouctonline.CanonicalDTO;
import grupoexito.rappiproductdetails.reactive.mapper.ParserDataToEntity;
import lombok.RequiredArgsConstructor;
import org.reactivecommons.async.api.HandlerRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.reactivecommons.async.api.HandlerRegistry.register;

@Configuration
@CustomEnableMessageListeners
@RequiredArgsConstructor
public class EventsSubscriptionConfig {

    @Value("${routing.key.product.price}")
    private String productPrice;

    private final ParserDataToEntity parser;
    private final ManagePricesOnlineController managePricesOnlineController;

    @Bean("integrationRegistry")
    public HandlerRegistry eventSubscriptions() {
        return register()
                .listenEvent(productPrice,
                        event -> managePricesOnlineController.processProducts(parser.buildCanonicalIn(event.getData())),
                        CanonicalDTO.class)
                ;
    }
}
