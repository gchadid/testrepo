package grupoexito.rappiproductdetails;

import com.rabbitmq.client.ConnectionFactory;
import grupoexito.rappiproductdetails.reactive.events.CustomReactiveMessageSender;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.reactivecommons.async.api.HandlerRegistry;
import org.reactivecommons.async.api.handlers.registered.RegisteredEventListener;
import org.reactivecommons.async.impl.HandlerResolver;
import org.reactivecommons.async.impl.config.ConnectionFactoryProvider;
import org.reactivecommons.async.impl.config.RabbitProperties;
import org.reactivecommons.async.impl.config.props.AsyncProps;
import org.reactivecommons.async.impl.config.props.BrokerConfigProps;
import org.reactivecommons.async.impl.converters.MessageConverter;
import org.reactivecommons.async.impl.converters.json.ObjectMapperSupplier;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RabbitConfigTest {
    @InjectMocks
    private RabbitMqConfig rabbitConfig;
    @Mock
    private ConnectionFactoryProvider provider;

    @Mock
    private MessageConverter converter;

    @Mock
    private BrokerConfigProps brokerConfigProps;

    @Mock
    private RabbitProperties rabbitProperties;

    @Mock
    private AsyncProps asyncProps;

    @Mock
    private ConnectionFactoryProvider connectionFactoryProvider;

    @Mock
    private ObjectMapperSupplier objectMapperSupplier;

    @Before
    public void setup() {
        ReflectionTestUtils.setField(rabbitConfig, "appName", "1");
        ReflectionTestUtils.setField(rabbitConfig, "elkHost", "1");
        ReflectionTestUtils.setField(rabbitConfig, "elkUserName", "1");
        ReflectionTestUtils.setField(rabbitConfig, "elkPassword", "1");
        ReflectionTestUtils.setField(rabbitConfig, "elkVH", "1");
        ReflectionTestUtils.setField(rabbitConfig, "elkPort", 1);
        ReflectionTestUtils.setField(rabbitConfig, "rabbitAutomaticRecoveryEnabled", true);
        ReflectionTestUtils.setField(rabbitConfig, "rabbitTopologyRecoveryEnabled", true);
        ReflectionTestUtils.setField(rabbitConfig, "rabbitHeartbeatSeconds", 30);
        ReflectionTestUtils.setField(rabbitConfig, "rabbitNetworkRecoveryInternalMillis", 20000);
        ReflectionTestUtils.setField(rabbitConfig, "rabbitConnectionTimeoutMillis", 20000);
        ReflectionTestUtils.setField(rabbitConfig, "sslProtocol", "TLSv1.2");
        ReflectionTestUtils.setField(rabbitConfig, "elkSslProtocol", "TLSv1.2");

    }

    @Test
    public void appConnectionFactoryELKTest() throws NoSuchAlgorithmException, KeyManagementException {
        assertThat(rabbitConfig.appConnectionFactoryELK(rabbitProperties))
                .isInstanceOf(ConnectionFactoryProvider.class);
    }

    @Test
    public void customReactiveSender() {
        ReflectionTestUtils.setField(rabbitConfig, "appName", "TEST");

        when(provider.getConnectionFactory()).thenReturn(new ConnectionFactory());
        when(rabbitProperties.getCache()).thenReturn(new RabbitProperties.Cache());
        when(brokerConfigProps.getAppName()).thenReturn("TEST");

        assertThat(rabbitConfig.customReactiveSender(provider, converter, brokerConfigProps, rabbitProperties))
                .isInstanceOf(CustomReactiveMessageSender.class);
    }

    @Test
    public void test_returns_handler_resolver_object() {
        ApplicationContext context = mock(ApplicationContext.class);
        HandlerRegistry registry = mock(HandlerRegistry.class);
        ConcurrentHashMap<String, RegisteredEventListener> eventListeners = new ConcurrentHashMap<>();
        when(context.getBean("integrationRegistry", HandlerRegistry.class)).thenReturn(registry);
        when(registry.getEventListeners()).thenReturn(Collections.emptyList());

        HandlerResolver resolver = rabbitConfig.integrationResolver(context);

        assertNotNull(resolver);
    }
}