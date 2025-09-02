package grupoexito.rappiproductdetails.reactive.events;

import grupoexito.rappiproductdetails.domain.common.CustomEventsGateway;
import grupoexito.rappiproductdetails.domain.common.Event;
import lombok.extern.java.Log;
import org.reactivecommons.async.impl.config.annotations.EnableDomainEventBus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.logging.Level;

import static reactor.core.publisher.Mono.from;

@Log
@Component
@EnableDomainEventBus
public class CustomReactiveEventsGateway implements CustomEventsGateway {


    private final CustomReactiveMessageSender customReactiveMessageSender;

    public CustomReactiveEventsGateway(@Qualifier("senderElk") CustomReactiveMessageSender customReactiveMessageSender) {
        this.customReactiveMessageSender = customReactiveMessageSender;
    }

    @Value("${elk.rabbitmq.exchange}")
    private String elkExchange;

    @Override
    public Mono<Void> emit(Event event) {
        log.log(Level.INFO, "Emitiendo evento de dominio: {0}: {1}", new String[]{event.name(), event.toString()});
        return from(customReactiveMessageSender.sendWithConfirm(event.getData(), elkExchange, event.name(),
                Collections.emptyMap())
                .onErrorMap(err -> new RuntimeException("Event send failure: " + event.name(), err)));
    }
}
