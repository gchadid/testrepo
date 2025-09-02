package grupoexito.rappiproductdetails.reactive.config.listenersconfig;

import com.rabbitmq.client.*;
import com.rabbitmq.client.impl.AMQImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.reactivecommons.api.domain.DomainEvent;
import org.reactivecommons.async.api.handlers.registered.RegisteredEventListener;
import org.reactivecommons.async.impl.DiscardNotifier;
import org.reactivecommons.async.impl.HandlerResolver;
import org.reactivecommons.async.impl.communications.ReactiveMessageListener;
import org.reactivecommons.async.impl.communications.TopologyCreator;
import org.reactivecommons.async.impl.converters.MessageConverter;
import org.reactivecommons.async.impl.exceptions.MessageConversionException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.rabbitmq.AcknowledgableDelivery;
import reactor.rabbitmq.BindingSpecification;
import reactor.rabbitmq.ExchangeSpecification;
import reactor.rabbitmq.Receiver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CustomGenericMessageListenerTest {
    private static final String TEST = "TEST";
    private static final Integer TEST_THREAD_SLEEP_MILLIS = 1000;

    @Mock
    private MessageConverter messageConverter;

    @Mock
    private HandlerResolver resolver;

    @Mock
    private ReactiveMessageListener messageListener;

    @Mock
    private Receiver receiver;

    @Mock
    private TopologyCreator creator;

    @Mock
    private DiscardNotifier discardNotifier;

    private Channel channel;

    private CustomApplicationEventListener applicationEventListenerDLQ;
    private CustomApplicationEventListener applicationEventListenerNonDLQ;
    private byte[] payload;
    private Envelope envelope;
    private Delivery delivery;
    private BiConsumer<Receiver.AcknowledgmentContext, Exception> exceptionHandler;

    @Before
    public void setUp() {

        String message = "{\"name\":\"TEST\",\"eventId\":\"TEST\",\"data\":\"SCHEDULER\"}";
        payload = message.getBytes(StandardCharsets.UTF_8);

        envelope = new Envelope(1, true, TEST, TEST);
        delivery = new Delivery(envelope, new AMQP.BasicProperties(), payload);
        exceptionHandler = (msj, ex) -> System.out.println("EXCEPTION");

        Map<String, RegisteredEventListener> eventListeners = Map.of(TEST, new RegisteredEventListener(TEST, event -> Mono.empty(), String.class));

        when(messageListener.getReceiver()).thenReturn(receiver);
        when(messageListener.getMaxConcurrency()).thenReturn(1);
        when(messageListener.getPrefetchCount()).thenReturn(1);
        when(messageListener.getTopologyCreator()).thenReturn(creator);
        when(resolver.getEventListeners()).thenReturn(eventListeners.values());
        when(resolver.getEventListener(any())).thenReturn(eventListeners.get(TEST));

        channel = getChannel();

        applicationEventListenerDLQ = new CustomApplicationEventListener(messageListener,
                TEST,
                resolver,
                TEST,
                messageConverter,
                true,
                2L,
                1,
                Optional.of(1),
                discardNotifier);

        applicationEventListenerNonDLQ = new CustomApplicationEventListener(messageListener,
                TEST,
                resolver,
                TEST,
                messageConverter,
                false,
                2L,
                1,
                Optional.of(1),
                discardNotifier);

    }

    @Test
    public void correctExecutionStartListenerWithoutDLQ() throws IOException, InterruptedException {

        AcknowledgableDelivery acknowledgableDelivery = new AcknowledgableDelivery(delivery, channel, exceptionHandler);

        when(messageConverter.readDomainEvent(any(), eq(String.class))).thenReturn(new DomainEvent<>(TEST, TEST, "SCHEDULER"));
        when(creator.bind(any(BindingSpecification.class))).thenReturn(Mono.just(new AMQImpl.Queue.BindOk()));
        when(creator.declare(any(ExchangeSpecification.class))).thenReturn(Mono.just(new AMQImpl.Exchange.DeclareOk()));
        when(creator.declareQueue(anyString(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(receiver.consumeManualAck(anyString(), any())).thenReturn(Flux.just(acknowledgableDelivery));

        applicationEventListenerNonDLQ.startListener();

        Thread.sleep(TEST_THREAD_SLEEP_MILLIS);

        verify(messageListener, times(2)).getMaxConcurrency();
        verify(messageListener, times(1)).getPrefetchCount();
        verify(messageListener, times(1)).getTopologyCreator();
        verify(resolver, times(2)).getEventListeners();
        verify(creator, times(1)).bind(any(BindingSpecification.class));
        verify(creator, times(1)).declare(any(ExchangeSpecification.class));
        verify(creator, times(1)).declareQueue(anyString(), any());
        verify(receiver, times(1)).consumeManualAck(anyString(), any());
        verify(resolver, times(1)).getEventListener(any());
        verify(messageConverter, times(1)).readDomainEvent(any(), eq(String.class));

    }

    @Test
    public void shouldAckNonRetrievableErrorMessageNonDLQ() throws IOException, InterruptedException {

        AcknowledgableDelivery acknowledgableDelivery = new AcknowledgableDelivery(delivery, channel, exceptionHandler);

        when(messageConverter.readDomainEvent(any(), eq(String.class))).thenThrow(new MessageConversionException("TEST"));
        when(creator.bind(any(BindingSpecification.class))).thenReturn(Mono.just(new AMQImpl.Queue.BindOk()));
        when(creator.declare(any(ExchangeSpecification.class))).thenReturn(Mono.just(new AMQImpl.Exchange.DeclareOk()));
        when(creator.declareQueue(anyString(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(receiver.consumeManualAck(anyString(), any())).thenReturn(Flux.just(acknowledgableDelivery));

        applicationEventListenerNonDLQ.startListener();

        Thread.sleep(TEST_THREAD_SLEEP_MILLIS);

        verify(messageListener, times(2)).getMaxConcurrency();
        verify(messageListener, times(1)).getPrefetchCount();
        verify(messageListener, times(1)).getTopologyCreator();
        verify(resolver, times(2)).getEventListeners();
        verify(creator, times(1)).bind(any(BindingSpecification.class));
        verify(creator, times(1)).declare(any(ExchangeSpecification.class));
        verify(creator, times(1)).declareQueue(anyString(), any());
        verify(receiver, times(1)).consumeManualAck(anyString(), any());
        verify(resolver, times(1)).getEventListener(any());
        verify(messageConverter, times(1)).readDomainEvent(any(), eq(String.class));

    }

    @Test
    public void shouldNotAckRetrievableErrorMessageNonDLQ() throws IOException, InterruptedException {

        AcknowledgableDelivery acknowledgableDelivery = new AcknowledgableDelivery(delivery, channel, exceptionHandler);

        when(messageConverter.readDomainEvent(any(), eq(String.class))).thenThrow(new RuntimeException("TEST"));
        when(creator.bind(any(BindingSpecification.class))).thenReturn(Mono.just(new AMQImpl.Queue.BindOk()));
        when(creator.declare(any(ExchangeSpecification.class))).thenReturn(Mono.just(new AMQImpl.Exchange.DeclareOk()));
        when(creator.declareQueue(anyString(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(receiver.consumeManualAck(anyString(), any())).thenReturn(Flux.just(acknowledgableDelivery));

        applicationEventListenerNonDLQ.startListener();

        Thread.sleep(TEST_THREAD_SLEEP_MILLIS);

        verify(messageListener, times(2)).getMaxConcurrency();
        verify(messageListener, times(1)).getPrefetchCount();
        verify(messageListener, times(1)).getTopologyCreator();
        verify(resolver, times(2)).getEventListeners();
        verify(creator, times(1)).bind(any(BindingSpecification.class));
        verify(creator, times(1)).declare(any(ExchangeSpecification.class));
        verify(creator, times(1)).declareQueue(anyString(), any());
        verify(receiver, times(1)).consumeManualAck(anyString(), any());
        verify(resolver, times(1)).getEventListener(any());
        verify(messageConverter, times(1)).readDomainEvent(any(), eq(String.class));

    }

    @Test
    public void correctExecutionStartListenerWithDLQ() throws IOException, InterruptedException {

        AcknowledgableDelivery acknowledgableDelivery = new AcknowledgableDelivery(delivery, channel, exceptionHandler);

        when(messageConverter.readDomainEvent(any(), eq(String.class))).thenReturn(new DomainEvent<>(TEST, TEST, "SCHEDULER"));
        when(creator.declare(any(ExchangeSpecification.class))).thenReturn(Mono.just(new AMQImpl.Exchange.DeclareOk()));
        when(creator.declareDLQ(anyString(), anyString(), anyInt(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(creator.declareQueue(anyString(), anyString(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(creator.bind(any(BindingSpecification.class))).thenReturn(Mono.just(new AMQImpl.Queue.BindOk()));
        when(receiver.consumeManualAck(anyString(), any())).thenReturn(Flux.just(acknowledgableDelivery));

        applicationEventListenerDLQ.startListener();

        Thread.sleep(TEST_THREAD_SLEEP_MILLIS);

        verify(messageListener, times(2)).getMaxConcurrency();
        verify(messageListener, times(1)).getPrefetchCount();
        verify(messageListener, times(1)).getTopologyCreator();
        verify(resolver, times(3)).getEventListeners();
        verify(creator, times(2)).bind(any(BindingSpecification.class));
        verify(creator, times(2)).declare(any(ExchangeSpecification.class));
        verify(creator, times(1)).declareDLQ(anyString(), anyString(), anyInt(), any());
        verify(creator, times(1)).declareQueue(anyString(), anyString(), any());
        verify(receiver, times(1)).consumeManualAck(anyString(), any());
        verify(resolver, times(1)).getEventListener(any());
        verify(messageConverter, times(1)).readDomainEvent(any(), eq(String.class));

    }

    @Test
    public void shouldRetryErrorMessageWithDLQ() throws IOException, InterruptedException {

        HashMap<String, Long> countHeaderDLQ = new HashMap<>();
        countHeaderDLQ.put("count", 1L);

        AMQP.BasicProperties amqpProperties = new AMQP.BasicProperties(null,
                null,
                Map.of("x-death", Collections.singletonList(countHeaderDLQ)),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);

        Delivery deliveryDLQ = new Delivery(envelope, amqpProperties, payload);
        AcknowledgableDelivery acknowledgableDelivery = new AcknowledgableDelivery(deliveryDLQ, channel, exceptionHandler);

        when(messageConverter.readDomainEvent(any(), eq(String.class))).thenThrow(new MessageConversionException("TEST"));
        when(creator.declare(any(ExchangeSpecification.class))).thenReturn(Mono.just(new AMQImpl.Exchange.DeclareOk()));
        when(creator.declareDLQ(anyString(), anyString(), anyInt(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(creator.declareQueue(anyString(), anyString(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(creator.bind(any(BindingSpecification.class))).thenReturn(Mono.just(new AMQImpl.Queue.BindOk()));
        when(receiver.consumeManualAck(anyString(), any())).thenReturn(Flux.just(acknowledgableDelivery));

        applicationEventListenerDLQ.startListener();

        Thread.sleep(TEST_THREAD_SLEEP_MILLIS);

        verify(messageListener, times(2)).getMaxConcurrency();
        verify(messageListener, times(1)).getPrefetchCount();
        verify(messageListener, times(1)).getTopologyCreator();
        verify(resolver, times(3)).getEventListeners();
        verify(creator, times(2)).bind(any(BindingSpecification.class));
        verify(creator, times(2)).declare(any(ExchangeSpecification.class));
        verify(creator, times(1)).declareDLQ(anyString(), anyString(), anyInt(), any());
        verify(creator, times(1)).declareQueue(anyString(), anyString(), any());
        verify(receiver, times(1)).consumeManualAck(anyString(), any());
        verify(resolver, times(1)).getEventListener(any());
        verify(messageConverter, times(1)).readDomainEvent(any(), eq(String.class));

    }

    @Test
    public void shouldDiscardErrorMessageWithDLQWhenMaxRetriesAreReached() throws IOException, InterruptedException {

        HashMap<String, Long> countHeaderDLQ = new HashMap<>();
        countHeaderDLQ.put("count", 2L);

        AMQP.BasicProperties amqpProperties = new AMQP.BasicProperties(null,
                null,
                Map.of("x-death", Collections.singletonList(countHeaderDLQ)),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);

        Delivery deliveryDLQ = new Delivery(envelope, amqpProperties, payload);
        AcknowledgableDelivery acknowledgableDelivery = new AcknowledgableDelivery(deliveryDLQ, channel, exceptionHandler);

        when(messageConverter.readDomainEvent(any(), eq(String.class))).thenThrow(new MessageConversionException("TEST"));
        when(creator.declare(any(ExchangeSpecification.class))).thenReturn(Mono.just(new AMQImpl.Exchange.DeclareOk()));
        when(creator.declareDLQ(anyString(), anyString(), anyInt(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(creator.declareQueue(anyString(), anyString(), any()))
                .thenReturn(Mono.just(new AMQImpl.Queue.DeclareOk(TEST, 1, 1)));
        when(creator.bind(any(BindingSpecification.class))).thenReturn(Mono.just(new AMQImpl.Queue.BindOk()));
        when(receiver.consumeManualAck(anyString(), any())).thenReturn(Flux.just(acknowledgableDelivery));
        when(discardNotifier.notifyDiscard(any())).thenReturn(Mono.empty());

        applicationEventListenerDLQ.startListener();

        Thread.sleep(TEST_THREAD_SLEEP_MILLIS);

        verify(messageListener, times(2)).getMaxConcurrency();
        verify(messageListener, times(1)).getPrefetchCount();
        verify(messageListener, times(1)).getTopologyCreator();
        verify(resolver, times(3)).getEventListeners();
        verify(creator, times(2)).bind(any(BindingSpecification.class));
        verify(creator, times(2)).declare(any(ExchangeSpecification.class));
        verify(creator, times(1)).declareDLQ(anyString(), anyString(), anyInt(), any());
        verify(creator, times(1)).declareQueue(anyString(), anyString(), any());
        verify(receiver, times(1)).consumeManualAck(anyString(), any());
        verify(resolver, times(1)).getEventListener(any());
        verify(messageConverter, times(1)).readDomainEvent(any(), eq(String.class));

    }

    private Channel getChannel() {
        return new Channel() {
            @Override
            public int getChannelNumber() {
                return 0;
            }

            @Override
            public Connection getConnection() {
                return null;
            }

            @Override
            public void close() throws IOException, TimeoutException {

            }

            @Override
            public void close(int closeCode, String closeMessage) throws IOException, TimeoutException {

            }

            @Override
            public void abort() throws IOException {

            }

            @Override
            public void abort(int closeCode, String closeMessage) throws IOException {

            }

            @Override
            public void addReturnListener(ReturnListener listener) {

            }

            @Override
            public ReturnListener addReturnListener(ReturnCallback returnCallback) {
                return null;
            }

            @Override
            public boolean removeReturnListener(ReturnListener listener) {
                return false;
            }

            @Override
            public void clearReturnListeners() {

            }

            @Override
            public void addConfirmListener(ConfirmListener listener) {

            }

            @Override
            public ConfirmListener addConfirmListener(ConfirmCallback ackCallback, ConfirmCallback nackCallback) {
                return null;
            }

            @Override
            public boolean removeConfirmListener(ConfirmListener listener) {
                return false;
            }

            @Override
            public void clearConfirmListeners() {

            }

            @Override
            public Consumer getDefaultConsumer() {
                return null;
            }

            @Override
            public void setDefaultConsumer(Consumer consumer) {

            }

            @Override
            public void basicQos(int prefetchSize, int prefetchCount, boolean global) throws IOException {

            }

            @Override
            public void basicQos(int prefetchCount, boolean global) throws IOException {

            }

            @Override
            public void basicQos(int prefetchCount) throws IOException {

            }

            @Override
            public void basicPublish(String exchange, String routingKey, AMQP.BasicProperties props, byte[] body) throws IOException {

            }

            @Override
            public void basicPublish(String exchange, String routingKey, boolean mandatory, AMQP.BasicProperties props, byte[] body) throws IOException {

            }

            @Override
            public void basicPublish(String exchange, String routingKey, boolean mandatory, boolean immediate, AMQP.BasicProperties props, byte[] body) throws IOException {

            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclare(String exchange, String type) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclare(String exchange, BuiltinExchangeType type) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclare(String exchange, String type, boolean durable) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclare(String exchange, BuiltinExchangeType type, boolean durable) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclare(String exchange, String type, boolean durable, boolean autoDelete, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclare(String exchange, BuiltinExchangeType type, boolean durable, boolean autoDelete, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclare(String exchange, String type, boolean durable, boolean autoDelete, boolean internal, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclare(String exchange, BuiltinExchangeType type, boolean durable, boolean autoDelete, boolean internal, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public void exchangeDeclareNoWait(String exchange, String type, boolean durable, boolean autoDelete, boolean internal, Map<String, Object> arguments) throws IOException {

            }

            @Override
            public void exchangeDeclareNoWait(String exchange, BuiltinExchangeType type, boolean durable, boolean autoDelete, boolean internal, Map<String, Object> arguments) throws IOException {

            }

            @Override
            public AMQP.Exchange.DeclareOk exchangeDeclarePassive(String name) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.DeleteOk exchangeDelete(String exchange, boolean ifUnused) throws IOException {
                return null;
            }

            @Override
            public void exchangeDeleteNoWait(String exchange, boolean ifUnused) throws IOException {

            }

            @Override
            public AMQP.Exchange.DeleteOk exchangeDelete(String exchange) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.BindOk exchangeBind(String destination, String source, String routingKey) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.BindOk exchangeBind(String destination, String source, String routingKey, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public void exchangeBindNoWait(String destination, String source, String routingKey, Map<String, Object> arguments) throws IOException {

            }

            @Override
            public AMQP.Exchange.UnbindOk exchangeUnbind(String destination, String source, String routingKey) throws IOException {
                return null;
            }

            @Override
            public AMQP.Exchange.UnbindOk exchangeUnbind(String destination, String source, String routingKey, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public void exchangeUnbindNoWait(String destination, String source, String routingKey, Map<String, Object> arguments) throws IOException {

            }

            @Override
            public AMQP.Queue.DeclareOk queueDeclare() throws IOException {
                return null;
            }

            @Override
            public AMQP.Queue.DeclareOk queueDeclare(String queue, boolean durable, boolean exclusive, boolean autoDelete, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public void queueDeclareNoWait(String queue, boolean durable, boolean exclusive, boolean autoDelete, Map<String, Object> arguments) throws IOException {

            }

            @Override
            public AMQP.Queue.DeclareOk queueDeclarePassive(String queue) throws IOException {
                return null;
            }

            @Override
            public AMQP.Queue.DeleteOk queueDelete(String queue) throws IOException {
                return null;
            }

            @Override
            public AMQP.Queue.DeleteOk queueDelete(String queue, boolean ifUnused, boolean ifEmpty) throws IOException {
                return null;
            }

            @Override
            public void queueDeleteNoWait(String queue, boolean ifUnused, boolean ifEmpty) throws IOException {

            }

            @Override
            public AMQP.Queue.BindOk queueBind(String queue, String exchange, String routingKey) throws IOException {
                return null;
            }

            @Override
            public AMQP.Queue.BindOk queueBind(String queue, String exchange, String routingKey, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public void queueBindNoWait(String queue, String exchange, String routingKey, Map<String, Object> arguments) throws IOException {

            }

            @Override
            public AMQP.Queue.UnbindOk queueUnbind(String queue, String exchange, String routingKey) throws IOException {
                return null;
            }

            @Override
            public AMQP.Queue.UnbindOk queueUnbind(String queue, String exchange, String routingKey, Map<String, Object> arguments) throws IOException {
                return null;
            }

            @Override
            public AMQP.Queue.PurgeOk queuePurge(String queue) throws IOException {
                return null;
            }

            @Override
            public GetResponse basicGet(String queue, boolean autoAck) throws IOException {
                return null;
            }

            @Override
            public void basicAck(long deliveryTag, boolean multiple) throws IOException {

            }

            @Override
            public void basicNack(long deliveryTag, boolean multiple, boolean requeue) throws IOException {

            }

            @Override
            public void basicReject(long deliveryTag, boolean requeue) throws IOException {

            }

            @Override
            public String basicConsume(String queue, Consumer callback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, DeliverCallback deliverCallback, CancelCallback cancelCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, DeliverCallback deliverCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, DeliverCallback deliverCallback, CancelCallback cancelCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, Consumer callback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, DeliverCallback deliverCallback, CancelCallback cancelCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, DeliverCallback deliverCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, DeliverCallback deliverCallback, CancelCallback cancelCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, Map<String, Object> arguments, Consumer callback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, Map<String, Object> arguments, DeliverCallback deliverCallback, CancelCallback cancelCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, Map<String, Object> arguments, DeliverCallback deliverCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, Map<String, Object> arguments, DeliverCallback deliverCallback, CancelCallback cancelCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, String consumerTag, Consumer callback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, String consumerTag, DeliverCallback deliverCallback, CancelCallback cancelCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, String consumerTag, DeliverCallback deliverCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, String consumerTag, DeliverCallback deliverCallback, CancelCallback cancelCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, String consumerTag, boolean noLocal, boolean exclusive, Map<String, Object> arguments, Consumer callback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, String consumerTag, boolean noLocal, boolean exclusive, Map<String, Object> arguments, DeliverCallback deliverCallback, CancelCallback cancelCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, String consumerTag, boolean noLocal, boolean exclusive, Map<String, Object> arguments, DeliverCallback deliverCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public String basicConsume(String queue, boolean autoAck, String consumerTag, boolean noLocal, boolean exclusive, Map<String, Object> arguments, DeliverCallback deliverCallback, CancelCallback cancelCallback, ConsumerShutdownSignalCallback shutdownSignalCallback) throws IOException {
                return null;
            }

            @Override
            public void basicCancel(String consumerTag) throws IOException {

            }

            @Override
            public AMQP.Basic.RecoverOk basicRecover() throws IOException {
                return null;
            }

            @Override
            public AMQP.Basic.RecoverOk basicRecover(boolean requeue) throws IOException {
                return null;
            }

            @Override
            public AMQP.Tx.SelectOk txSelect() throws IOException {
                return null;
            }

            @Override
            public AMQP.Tx.CommitOk txCommit() throws IOException {
                return null;
            }

            @Override
            public AMQP.Tx.RollbackOk txRollback() throws IOException {
                return null;
            }

            @Override
            public AMQP.Confirm.SelectOk confirmSelect() throws IOException {
                return null;
            }

            @Override
            public long getNextPublishSeqNo() {
                return 0;
            }

            @Override
            public boolean waitForConfirms() throws InterruptedException {
                return false;
            }

            @Override
            public boolean waitForConfirms(long timeout) throws InterruptedException, TimeoutException {
                return false;
            }

            @Override
            public void waitForConfirmsOrDie() throws IOException, InterruptedException {

            }

            @Override
            public void waitForConfirmsOrDie(long timeout) throws IOException, InterruptedException, TimeoutException {

            }

            @Override
            public void asyncRpc(Method method) throws IOException {

            }

            @Override
            public Command rpc(Method method) throws IOException {
                return null;
            }

            @Override
            public long messageCount(String queue) throws IOException {
                return 0;
            }

            @Override
            public long consumerCount(String queue) throws IOException {
                return 0;
            }

            @Override
            public CompletableFuture<Command> asyncCompletableRpc(Method method) throws IOException {
                return null;
            }

            @Override
            public void addShutdownListener(ShutdownListener listener) {

            }

            @Override
            public void removeShutdownListener(ShutdownListener listener) {

            }

            @Override
            public ShutdownSignalException getCloseReason() {
                return null;
            }

            @Override
            public void notifyListeners() {

            }

            @Override
            public boolean isOpen() {
                return false;
            }
        };
    }

}