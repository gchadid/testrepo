package grupoexito.rappiproductdetails.reactive.config;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.reactivecommons.async.api.HandlerRegistry;
import org.reactivecommons.async.api.handlers.registered.RegisteredEventListener;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class EventsSubscriptionConfigTest {
    @InjectMocks
    private EventsSubscriptionConfig config;

    @Test
    public void shouldRegisterEvent() {
        final HandlerRegistry registry = config.eventSubscriptions();
        final List<RegisteredEventListener> eventListeners = registry.getEventListeners();
        assertThat(eventListeners).hasSize(1);
    }
}