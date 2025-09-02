package grupoexito.rappiproductdetails.controller;

import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.canonico.Header;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceDataRedisRepository;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import grupoexito.rappiproductdetails.domain.productonline.PriceList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;


@RunWith(MockitoJUnitRunner.class)
public class ManagePricesOnlineControllerTest {
    private static final String TEST = "Test";
    @InjectMocks
    private ManagePricesOnlineController controller;
    @Mock
    private TraceabilitySender traceabilitySender;
    @Mock
    private PriceDataRedisRepository priceDataRedisRepository;

    private ProductResponse productResponse;
    private PriceList priceList;
    private Canonico<PriceList> canonico;
    private Canonico<Object> canonicoTrace;

    @Before
    public void setUp() throws Exception {

        ReflectionTestUtils.setField(controller, "redisResponseTimeOut", 123);

        productResponse = ProductResponse.builder()
                .build();

        priceList = PriceList.builder()
                .productOnlineList(List.of(productResponse))
                .build();

        canonico = Canonico.<PriceList>builder()
                .header(Header.builder()
                        .transactionId(TEST)
                        .applicationId(TEST)
                        .build())
                .data(priceList).build();

        canonicoTrace = Canonico.<Object>builder()
                .header(Header.builder()
                        .transactionId(TEST)
                        .applicationId(TEST)
                        .build())
                .data(new Object()).build();
    }

    @Test
    public void ManagePriceOnlineSuccessTest(){
        Mockito.when(traceabilitySender.emitTransactionInToElk(any(), anyString(), anyString(), anyString()))
                .thenReturn(Mono.just(canonicoTrace));


        StepVerifier.create(controller.processProducts(canonico))
                .verifyComplete();
    }

    }