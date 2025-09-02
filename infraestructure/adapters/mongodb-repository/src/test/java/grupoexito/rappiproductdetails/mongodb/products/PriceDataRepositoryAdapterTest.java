package grupoexito.rappiproductdetails.mongodb.products;

import grupoexito.rappiproductdetails.domain.producto.Product;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import grupoexito.rappiproductdetails.mongodb.products.data.ClavePrimaria;
import grupoexito.rappiproductdetails.mongodb.products.data.PriceCoreData;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.Date;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class PriceDataRepositoryAdapterTest {
    @InjectMocks
    private PriceDataRepositoryAdapter repositoryAdapter;

    @Mock
    private ReactiveMongoTemplate mongoTemplate;
    private PriceCoreData priceCoreData;
    private Product product;
    private ProductResponse productResponse;

    private static final String TEST = "TEST";

    @Before
    public void setUp() {
        priceCoreData = PriceCoreData.builder()
                .id(ClavePrimaria.builder()
                        .plu(1)
                        .dependence(TEST)
                        .build()
                )
                .salePrice(1D)
                .listPrice(1D)
                .dateSinco(Date.from(Instant.parse("2023-12-03T10:15:30.00Z")))
                .build();

        product = Product.builder()
                .plu(1)
                .dependence(TEST)
                .build();

        productResponse = ProductResponse.builder()
                .plu(1)
                .salePrice(1D)
                .listPrice(1D)
                .dependencia(TEST)
                .dateSinco(Date.from(Instant.parse("2023-12-03T10:15:30.00Z")))
                .responseTime("MongoDB response time: 0ms")
                .build();
    }

    @Test
    public void testFindProduct_Success() {
        Mockito.when(mongoTemplate.findOne(Mockito.any(), Mockito.eq(PriceCoreData.class)))
                .thenReturn(Mono.just(priceCoreData));

        Mono<ProductResponse> resultMono = repositoryAdapter.findProduct(product);

        StepVerifier.create(resultMono)
                .expectNext(productResponse)
                .verifyComplete();

        verify(mongoTemplate, times(1)).findOne(Mockito.any(), Mockito.eq(PriceCoreData.class));
    }

    @Test
    public void testFindProductNotFound() {

        Mockito.when(mongoTemplate.findOne(Mockito.any(), Mockito.eq(PriceCoreData.class)))
                .thenReturn(Mono.empty());


        Mono<ProductResponse> resultMono = repositoryAdapter.findProduct(product);

        StepVerifier.create(resultMono)
                .verifyError();

        verify(mongoTemplate, times(1)).findOne(Mockito.any(), Mockito.eq(PriceCoreData.class));
    }
}