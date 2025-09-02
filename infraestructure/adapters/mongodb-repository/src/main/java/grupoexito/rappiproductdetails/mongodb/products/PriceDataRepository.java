package grupoexito.rappiproductdetails.mongodb.products;

import grupoexito.rappiproductdetails.mongodb.products.data.ClavePrimaria;
import grupoexito.rappiproductdetails.mongodb.products.data.PriceCoreData;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface PriceDataRepository extends ReactiveCrudRepository<PriceCoreData, ClavePrimaria>, ReactiveQueryByExampleExecutor<PriceCoreData> {
}
