package grupoexito.rappiproductdetails.controller;

import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.canonico.Header;
import grupoexito.domain.common.ErrorEnum;
import grupoexito.rappiproductdetails.domain.common.CustomEventsGateway;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class TraceabilitySenderTest {

    @Mock
    private CustomEventsGateway elkEventsGateway;

    private TraceabilitySender traceabilitySender;
    private Canonico<Double> canonico;
    private Canonico<Double> expectedResponse;

    @Before
    public void setUp() {

        Mockito.when(elkEventsGateway.emit(any()))
                .thenReturn(Mono.empty());

        canonico = Canonico.<Double>builder()
                .header(Header.builder()
                        .applicationId("1")
                        .hostname("1")
                        .transactionId("1")
                        .user("1")
                        .errors(Collections.singletonList(
                                grupoexito.domain.canonico.ErrorModel.builder()
                                        .code(ErrorEnum.Type.EXITOSO.getCode())
                                        .type(ErrorEnum.Type.EXITOSO.getMessage())
                                        .build()
                        ))
                        .build())
                .data(1d)
                .build();

        expectedResponse = Canonico.<Double>builder()
                .header(Header.builder()
                        .applicationId("1")
                        .transactionId("1")
                        .hostname("1")
                        .user("1")
                        .errors(Collections.singletonList(
                                grupoexito.domain.canonico.ErrorModel.builder()
                                        .code(ErrorEnum.Type.EXITOSO.getCode())
                                        .type(ErrorEnum.Type.EXITOSO.getMessage())
                                        .build()
                        ))
                        .build())
                .data(1d)
                .build();

        traceabilitySender = new TraceabilitySender(elkEventsGateway, "1", "1");
    }

    @Test
    public void emitTransactionInToElkTest() {

        final Mono<Canonico<Double>> canonicoMono = traceabilitySender.emitTransactionInToElk(canonico, "1",
                "1", "1");

        StepVerifier.create(canonicoMono)
                .expectNext(expectedResponse)
                .verifyComplete();
    }

    @Test
    public void emitTransactionOutToElkTest() {

        final Canonico<String> newCanonico = Canonico.<String>builder()
                .header(Header.builder().build())
                .data("1")
                .build();

        final Mono<Canonico> canonicoMono = traceabilitySender.emitTransactionOutToElk(newCanonico, "1",
                "1");

        StepVerifier.create(canonicoMono)
                .expectNext(newCanonico)
                .verifyComplete();
    }

    @Test
    public void emitTransactionOutToBruleElkTest() {

        final Canonico<String> newCanonico = Canonico.<String>builder()
                .header(Header.builder().build())
                .data("1")
                .build();

        final Mono<Canonico> canonicoMono = traceabilitySender.emitTransactionOutToElkBrules(newCanonico, "1",
                "1");

        StepVerifier.create(canonicoMono)
                .expectNext(newCanonico)
                .verifyComplete();
    }
    @Test
    public void emitTransactionOutToElkErrorTest() {

        final Canonico<String> newCanonico = Canonico.<String>builder()
                .header(Header.builder().build())
                .data("1")
                .build();

        final Mono<Void> canonicoMono = traceabilitySender.emitTransactionOutToElkError(newCanonico, "1",
                "1", "1");

        StepVerifier.create(canonicoMono)
                .expectNextCount(0)
                .verifyComplete();
    }

}
