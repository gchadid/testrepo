package grupoexito.rappiproductdetails.redis.products;

import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProductsRedisDataAdapterRepositoryTest {

    @Mock
    private ReactiveRedisTemplate<String, ProductResponse> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, ProductResponse> reactiveValueOperations;

    @InjectMocks
    private ProductsRedisDataAdapterRepository adapterRepository;

    String dependence = "35";
    int plu = 123;
    ProductResponse productResponse;

    @Before
    public void setUp() {
        ReflectionTestUtils.setField(adapterRepository, "redisKeyTtl", 10);

        productResponse = ProductResponse.builder()
                .plu(plu)
                .dependencia(dependence)
                .listPrice(10.0)
                .salePrice(8.0)
                .dateSinco(new Date())
                .responseTime("")
                .build();
    }

    @Test
    public void test_saveProductResponseInCache() {
        // Mock dependencies
        when(redisTemplate.opsForValue()).thenReturn(reactiveValueOperations);
        // Mock RedisTemplate behavior
        when(reactiveValueOperations.setIfAbsent(anyString(), any(ProductResponse.class), any(Duration.class)))
                .thenReturn(Mono.just(true));

        StepVerifier.create(adapterRepository.saveProductResponseInCache(productResponse))
                .assertNext(result -> assertEquals(Boolean.TRUE, result))
                .verifyComplete();

        verify(redisTemplate).opsForValue();
        verify(reactiveValueOperations).setIfAbsent(anyString(), any(ProductResponse.class), any(Duration.class));
    }

    @Test
    public void errorSettingCacheDetailResponseData() {
        when(redisTemplate.opsForValue()).thenReturn(reactiveValueOperations);
        when(reactiveValueOperations.setIfAbsent(anyString(), any(), any())).thenReturn(Mono.error(new RuntimeException("TEST")));

        Mono<Boolean> response = adapterRepository.saveProductResponseInCache(productResponse);

        StepVerifier.create(response)
                .verifyErrorSatisfies(error ->
                        assertThat(error).hasMessage("Error setting item in redis. Key: 35:123. " +
                                "Exception Cause: java.lang.RuntimeException: TEST"));
        verify(redisTemplate).opsForValue();
        verify(reactiveValueOperations).setIfAbsent(anyString(), any(), any());
    }

    @Test
    public void test_getCachedProductResponse() {
        // Mock dependencies
        when(redisTemplate.opsForValue()).thenReturn(reactiveValueOperations);
        when(reactiveValueOperations.get(anyString())).thenReturn(Mono.just(productResponse));

        // Invoke the method under test
        StepVerifier.create(adapterRepository.getCachedProductResponse(dependence, plu))
                .assertNext(result -> assertEquals(productResponse,
                        result.toBuilder().responseTime("").build()))
                .verifyComplete();

        verify(redisTemplate).opsForValue();
        verify(reactiveValueOperations).get(anyString());
    }

    @Test
    public void errorGettingCacheDetailResponseData() {
        when(redisTemplate.opsForValue()).thenReturn(reactiveValueOperations);
        when(reactiveValueOperations.get(anyString())).thenReturn(Mono.error(new RuntimeException("TEST")));

        StepVerifier.create(adapterRepository.getCachedProductResponse(dependence, plu))
                .verifyErrorSatisfies(error ->
                        assertThat(error).hasMessage("Error getting item from redis. Key: 35:123. " +
                                "Exception Cause: java.lang.RuntimeException: TEST"));
        verify(redisTemplate).opsForValue();
        verify(reactiveValueOperations).get(anyString());
    }

}