package grupoexito.rappiproductdetails.reactive.events;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.reactivecommons.async.impl.RabbitMessage;
import org.reactivecommons.async.impl.communications.TopologyCreator;
import org.reactivecommons.async.impl.converters.MessageConverter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.rabbitmq.Sender;
import reactor.test.StepVerifier;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
@RunWith(MockitoJUnitRunner.class)
public class CustomReactiveMessageSenderTest {

    @Mock
    private Sender sender;

    @Mock
    private MessageConverter messageConverter;

    @Mock
    private TopologyCreator topologyCreator;

    @InjectMocks
    private CustomReactiveMessageSender customReactiveMessageSender;

    @Test
    public void sendWithConfirmTest() {

        Mockito.when(sender.sendWithPublishConfirms(any()))
                .thenReturn(Flux.empty());

        Mockito.when(messageConverter.toMessage(any()))
                .thenReturn(new RabbitMessage(new byte[]{}, new RabbitMessage.RabbitMessageProperties()));

        final Mono<Void> actualResponse = customReactiveMessageSender
                .sendWithConfirm(1d, "1", "1", Collections.emptyMap());

        StepVerifier.create(actualResponse)
                .expectComplete()
                .verify();
    }
}