package grupoexito.rappiproductdetails.controller;

import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.canonico.Header;
import grupoexito.rappiproductdetails.domain.producto.Product;
import grupoexito.rappiproductdetails.domain.producto.ProductList;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceCoreMongoRepository;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceDataRedisRepository;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import grupoexito.rappiproductdetails.domain.producto.response.Response;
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

import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class SearchProductsControllerTest {
    private static final String TEST = "Test";
    @InjectMocks
    private SearchProductsController controller;
    @Mock
    private TraceabilitySender traceabilitySender;
    @Mock
    private PriceCoreMongoRepository priceCoreMongoRepository;
    @Mock
    private PriceDataRedisRepository priceDataRedisRepository;


    private ProductList productList;
    private ProductList productListErrors;
    private Canonico<Object> canonico;
    private ProductResponse productResponse;
    private Response response;
    private Response responseErrorEntrada;

    @Before
    public void setUp() throws Exception {

        ReflectionTestUtils.setField(controller, "redisResponseTimeOut", 123);

        productList = ProductList.builder()
                .error("")
                .products(Collections.singletonList(Product.builder()
                        .dependence(TEST)
                        .plu(1)
                        .build()))
                .build();
        productListErrors = ProductList.builder()
                .error("Hay un error")
                .products(Collections.emptyList())
                .build();
        canonico = Canonico.<Object>builder()
                .header(Header.builder()
                        .transactionId(TEST)
                        .applicationId(TEST)
                        .build())
                .data(new Object()).build();
        productResponse = ProductResponse.builder()
                .plu(1)
                .salePrice(1D)
                .listPrice(1D)
                .dependencia(TEST)
                .dateSinco(Date.from(Instant.parse("2023-12-03T10:15:30.00Z")))
                .build();
        response = Response.builder()
                .productResponses(List.of(productResponse))
                .errorMessages("")
                .build();
        responseErrorEntrada = Response.builder()
                .productResponses(null)
                .errorMessages("Error en el mensaje de entrada")
                .build();
    }

    @Test
    public void SearchProductsSuccessTest() {
        Mockito.when(traceabilitySender.emitTransactionInToElk(any(), anyString(), anyString(), anyString()))
                .thenReturn(Mono.just(canonico));
        Mockito.when(priceCoreMongoRepository.findProduct(any()))
                .thenReturn(Mono.just(productResponse));
        Mockito.when(traceabilitySender.emitTransactionOutToElk(any(), anyString(), anyString()))
                .thenReturn(Mono.just(canonico));
        StepVerifier.create(controller.initProcessInputProducts(productList))
                .expectNext(response)
                .verifyComplete();
        verify(traceabilitySender, times(1))
                .emitTransactionInToElk(any(), anyString(), anyString(), anyString());
        verify(priceCoreMongoRepository, times(1)).findProduct(any());
        verify(traceabilitySender, times(2))
                .emitTransactionOutToElk(any(), anyString(), anyString());
    }

    @Test
    public void SearchProductsErrorRequestTest() {
        Mockito.when(traceabilitySender.emitTransactionInToElk(any(), anyString(), anyString(), anyString()))
                .thenReturn(Mono.just(canonico));
        Mockito.when(traceabilitySender.emitTransactionOutToElkError(any(), anyString(), anyString(), anyString()))
                .thenReturn(Mono.empty());

        StepVerifier.create(controller.initProcessInputProducts(productListErrors))
                .expectNext(responseErrorEntrada)
                .verifyComplete();
        verify(traceabilitySender, times(1))
                .emitTransactionInToElk(any(), anyString(), anyString(), anyString());
        verify(traceabilitySender, times(1))
                .emitTransactionOutToElkError(any(), anyString(), anyString(), anyString());
        verify(priceCoreMongoRepository, times(0)).findProduct(any());
        verify(traceabilitySender, times(0))
                .emitTransactionOutToElk(any(), anyString(), anyString());
    }

}