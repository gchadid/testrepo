package grupoexito.rappiproductdetails.reactive.config.listenersconfig;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Delivery;
import com.rabbitmq.client.Envelope;
import com.rabbitmq.client.impl.AMQImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.reactivecommons.api.domain.DomainEvent;
import org.reactivecommons.async.api.handlers.registered.RegisteredEventListener;
import org.reactivecommons.async.impl.HandlerResolver;
import org.reactivecommons.async.impl.RabbitMessage;
import org.reactivecommons.async.impl.communications.Message;
import org.reactivecommons.async.impl.communications.ReactiveMessageListener;
import org.reactivecommons.async.impl.communications.TopologyCreator;
import org.reactivecommons.async.impl.converters.MessageConverter;
import reactor.core.publisher.Mono;
import reactor.rabbitmq.AcknowledgableDelivery;
import reactor.rabbitmq.BindingSpecification;
import reactor.rabbitmq.ExchangeSpecification;
import reactor.rabbitmq.Receiver;
import reactor.test.StepVerifier;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CustomApplicationEventListenerTest {
    private static final String TEST =  "TEST";

    @Mock
    private MessageConverter messageConverter;

    @Mock
    private HandlerResolver resolver;

    @Mock
    private ReactiveMessageListener receiver;

    @Mock
    private TopologyCreator creator;

    @Mock
    private Channel channel;

    private CustomApplicationEventListener applicationEventListener;

    @Before
    public void setUp(){

        applicationEventListener = new CustomApplicationEventListener(receiver,
                TEST,
                resolver,
                TEST,
                messageConverter,
                false,
                1L,
                1,
                Optional.of(1),
                null);

    }

    @Test
    public void correctExecutionSetUpBindingsWithoutDLQRetry(){

        Map<String, RegisteredEventListener> eventListeners = Map.of(TEST,
                new RegisteredEventListener(TEST, event -> Mono.empty(), String.class));

        when(resolver.getEventListeners()).thenReturn(eventListeners.values());
        when(creator.bind(any(BindingSpecification.class))).thenReturn(Mono.just(new AMQImpl.Queue.BindOk()));
        when(creator.declare(any(ExchangeSpecification.class))).thenReturn(Mono.just(new AMQImpl.Exchange.DeclareOk()));
        when(creator.declareQueue(anyString(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));

        StepVerifier.create(applicationEventListener.setUpBindings(creator)).verifyComplete();

    }

    @Test
    public void correctExecutionSetUpBindingsWithDLQRetry(){

        CustomApplicationEventListener applicationEventListenerDLQ = new CustomApplicationEventListener(receiver,
                TEST,
                resolver,
                TEST,
                messageConverter,
                true,
                1L,
                1,
                Optional.of(1),
                null);

        Map<String, RegisteredEventListener> eventListeners = Map.of(TEST,
                new RegisteredEventListener(TEST, event -> Mono.empty(), String.class));

        when(creator.declare(any(ExchangeSpecification.class))).thenReturn(Mono.just(new AMQImpl.Exchange.DeclareOk()));
        when(creator.declareDLQ(anyString(), anyString(), anyInt(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(creator.declareQueue(anyString(), anyString(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(resolver.getEventListeners()).thenReturn(eventListeners.values());
        when(creator.bind(any(BindingSpecification.class))).thenReturn(Mono.just(new AMQImpl.Queue.BindOk()));

        StepVerifier.create(applicationEventListenerDLQ.setUpBindings(creator)).verifyComplete();

    }

    @Test
    public void correctExecutionRawMessageHandler(){

        String message = "{\"name\":\"TEST\",\"eventId\":\"TEST\",\"data\":\"SCHEDULER\"}";
        byte [] payload = message.getBytes(StandardCharsets.UTF_8);

        Envelope envelope = new Envelope(1, true, TEST, TEST);
        Delivery delivery = new Delivery(envelope, new AMQP.BasicProperties(), payload);
        Message processMessage = RabbitMessage.fromDelivery(delivery);

        Map<String, RegisteredEventListener> eventListeners = Map.of(TEST,
                new RegisteredEventListener(TEST,
                        event -> Mono.just("Raw handler " + event)
                                .map(execResult -> {
                                    System.out.println(execResult);
                                    return execResult;
                                })
                                .then(),
                        String.class));


        when(resolver.getEventListeners()).thenReturn(eventListeners.values());
        when(resolver.getEventListener(any())).thenReturn(eventListeners.get(TEST));
        when(messageConverter.readDomainEvent(any(), eq(String.class))).thenReturn(new DomainEvent<>(TEST, TEST, "SCHEDULER"));

        StepVerifier.create(applicationEventListener.rawMessageHandler(TEST).apply(processMessage)).verifyComplete();

    }

    @Test
    public void correctExecutionGetExecutorPath(){

        String message = "{\"name\":\"TEST\",\"eventId\":\"TEST\",\"data\":\"SCHEDULER\"}";
        byte [] payload = message.getBytes(StandardCharsets.UTF_8);

        Envelope envelope = new Envelope(1, true, TEST, TEST);
        Delivery delivery = new Delivery(envelope, new AMQP.BasicProperties(), payload);
        BiConsumer<Receiver.AcknowledgmentContext, Exception> exceptionHandler = (msj, ex) -> System.out.println("EXCEPTION");
        AcknowledgableDelivery acknowledgableDelivery = new AcknowledgableDelivery(delivery, channel, exceptionHandler);

        String executorPath = applicationEventListener.getExecutorPath(acknowledgableDelivery);

        assertThat(executorPath).isNotBlank().isEqualTo(TEST);
    }
}