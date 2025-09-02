package grupoexito.rappiproductdetails.domain.producto.gateway;

import grupoexito.rappiproductdetails.domain.producto.Product;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import reactor.core.publisher.Mono;

public interface PriceCoreMongoRepository {
    Mono<ProductResponse> findProduct(Product product);
}
