package grupoexito.rappiproductdetails.redis.products;

import grupoexito.rappiproductdetails.domain.producto.gateway.PriceDataRedisRepository;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.time.Duration;
import java.util.logging.Level;

@Repository
@Log
@ConditionalOnProperty(name = "use.redis.caching", havingValue = "true")
public class ProductsRedisDataAdapterRepository implements PriceDataRedisRepository {

    @Qualifier("productsResponseDataTemplate")
    private final ReactiveRedisTemplate<String, ProductResponse> redisTemplate;

    @Value("${redis.key.ttl}")
    private Integer redisKeyTtl;

    public ProductsRedisDataAdapterRepository(@Qualifier("productsResponseDataTemplate") ReactiveRedisTemplate<String, ProductResponse> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Mono<Boolean> saveProductResponseInCache(ProductResponse productResponse) {
        String key = generateKey(productResponse.getDependencia(), productResponse.getPlu());
        return  setValue(key, productResponse)
                .doOnNext(response -> log.log(Level.INFO, "Product obtained from redis. Response: ".concat(String.valueOf(response))))
                .onErrorResume(error -> Mono.error(new RuntimeException("Error setting item in redis. Key: "
                        .concat(key).concat(". Exception Cause: ").concat(error.toString()))));
    }

    private String generateKey(String dependence, Integer plu) {
        return dependence
                .concat(":") + plu;
    }

    private Mono<Boolean> setValue(String key, ProductResponse response) {
        return redisTemplate.opsForValue()
                .setIfAbsent(key, response, Duration.ofSeconds(redisKeyTtl));
    }

    @Override
    public Mono<ProductResponse> getCachedProductResponse(String dependence, Integer plu) {
        String key = generateKey(dependence, plu);
        return getProductsResponseData(key)
                .map(product -> product.getT2().toBuilder()
                        .responseTime("Redis response time: " + product.getT1() + "ms").build()
                )
                .doOnNext(locationResponse -> log.log(Level.INFO, "Product obtained from redis. Key: ".concat(key)))
                .onErrorResume(error -> Mono.error(new RuntimeException("Error getting item from redis. Key: "
                        .concat(key).concat(". Exception Cause: ").concat(error.toString()))));
    }

    public Mono<Tuple2<Long,  ProductResponse>> getProductsResponseData(String key) {
        return redisTemplate.opsForValue().get(key)
                .elapsed();
    }

}
