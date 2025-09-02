package grupoexito.rappiproductdetails.domain.producto.gateway;

import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import reactor.core.publisher.Mono;

public interface PriceDataRedisRepository {
    Mono<Boolean> saveProductResponseInCache(ProductResponse productResponse);
    Mono<ProductResponse> getCachedProductResponse(String dependence, Integer plu);

}
