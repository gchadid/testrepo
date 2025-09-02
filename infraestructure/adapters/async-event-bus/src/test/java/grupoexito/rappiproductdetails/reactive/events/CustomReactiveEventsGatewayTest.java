package grupoexito.rappiproductdetails.reactive.events;

import grupoexito.rappiproductdetails.domain.common.Event;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.test.publisher.PublisherProbe;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class CustomReactiveEventsGatewayTest {
    private final CustomReactiveMessageSender customReactiveMessageSender = mock(CustomReactiveMessageSender.class);
    private CustomReactiveEventsGateway gateway;

    private final ArgumentCaptor<String> captor = forClass(String.class);

    @Before
    public void setUp() {
        gateway = new CustomReactiveEventsGateway(customReactiveMessageSender);
        ReflectionTestUtils.setField(gateway, "elkExchange", "1");
    }

    @Test
    public void testEmit() {
        when(customReactiveMessageSender.sendWithConfirm(any(), any(), any(), any()))
                .thenReturn(Mono.empty());

        final Mono<Void> result = gateway.emit(new MyEvent("1"));

        StepVerifier.create(result)
                .verifyComplete();

        verify(customReactiveMessageSender)
                .sendWithConfirm(captor.capture(), eq("1"), eq("test.event"), eq(Collections.emptyMap()));

        final String eventData = captor.getValue();
        assertThat(eventData).isEqualTo("1");
    }

    @Test
    public void shouldRespectBasicReactiveStreamContract() {
        PublisherProbe probe = PublisherProbe.empty();

        when(customReactiveMessageSender.sendWithConfirm(any(), any(), any(), any()))
                .thenReturn(probe.mono());

        final Mono<Void> result = gateway.emit(new MyEvent("1"));

        StepVerifier.create(result).verifyComplete();
        probe.assertWasSubscribed();
        probe.assertWasNotCancelled();
        probe.assertWasRequested();
    }


    @Data
    @AllArgsConstructor
    private static class MyEvent implements Event {

        private final String data;

        @Override
        public String name() {
            return "test.event";
        }

        @Override
        public Object getData() {
            return this.data;
        }
    }
}