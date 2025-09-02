package grupoexito.rappiproductdetails.mongodb.products;

import com.grupoexito.rappiproductdetails.reactive.repository.mongo.AdapterOperations;
import grupoexito.rappiproductdetails.domain.common.ex.BusinessException;
import grupoexito.rappiproductdetails.domain.producto.Product;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceCoreMongoRepository;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import grupoexito.rappiproductdetails.mongodb.products.data.ClavePrimaria;
import grupoexito.rappiproductdetails.mongodb.products.data.PriceCoreData;
import lombok.extern.java.Log;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Log
@Repository
public class PriceDataRepositoryAdapter extends AdapterOperations<ProductResponse, PriceCoreData, ClavePrimaria, PriceDataRepository> implements PriceCoreMongoRepository {

    @Qualifier("integrationMongoTemplate")
    private final ReactiveMongoTemplate mongoTemplate;

    private String ID = "_id";

    public PriceDataRepositoryAdapter(@Qualifier("integrationMongoTemplate") ReactiveMongoTemplate mongoTemplate,
                                      PriceDataRepository repository,
                                      ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.mapBuilder(d, ProductResponse.ProductResponseBuilder.class).build());
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Mono<ProductResponse> findProduct(Product product) {
        try {
            final Query query = new Query();
            return mongoTemplate.findOne(query.addCriteria(
                            new Criteria().andOperator(
                                     Criteria.where(ID).is(product)
                            )), PriceCoreData.class)
                    .elapsed()
                    .flatMap(priceCoreData -> Mono.just(buildProductResponse(priceCoreData.getT2(), priceCoreData.getT1())))
                    .switchIfEmpty(Mono.defer(() -> Mono
                            .error(new BusinessException(BusinessException.Type.PRODUCT_NOT_FOUND, " plu: " + product.getPlu() + " dependence: " + product.getDependence()))));
        } catch (Exception e) {
            return Mono.error(new RuntimeException("Adapter PriceDataRepository error:" + e.toString()));
        }
    }

    private ProductResponse buildProductResponse(PriceCoreData priceCoreData, Long time) {
        return ProductResponse.builder()
                .plu(priceCoreData.getId().getPlu())
                .dependencia(priceCoreData.getId().getDependence())
                .listPrice(priceCoreData.getListPrice())
                .salePrice(priceCoreData.getSalePrice())
                .dateSinco(priceCoreData.getDateSinco())
                .responseTime("MongoDB response time: " + time + "ms")
                .build();
    }

}
