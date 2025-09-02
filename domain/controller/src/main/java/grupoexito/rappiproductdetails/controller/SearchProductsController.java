package grupoexito.rappiproductdetails.controller;

import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.common.StatusEnum;
import grupoexito.rappiproductdetails.domain.common.ex.BusinessException;
import grupoexito.rappiproductdetails.domain.event.CanonicoFactory;
import grupoexito.rappiproductdetails.domain.producto.Product;
import grupoexito.rappiproductdetails.domain.producto.ProductEnum;
import grupoexito.rappiproductdetails.domain.producto.ProductList;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceCoreMongoRepository;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceDataRedisRepository;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import grupoexito.rappiproductdetails.domain.producto.response.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;
import java.util.logging.Level;

@Log
@RequiredArgsConstructor
@SuppressWarnings("unchecked")
public class SearchProductsController implements CanonicoFactory {

    private final TraceabilitySender traceabilitySender;
    private final PriceCoreMongoRepository priceCoreMongoRepository;
    private final PriceDataRedisRepository priceDataRedisRepository;

    private final Integer redisResponseTimeOut;

    private final Boolean redisUseCaching;

    private static final String OPERATION = "process-find-products";

    public Mono<Response> initProcessInputProducts(ProductList productList) {
        String traceId= UUID.randomUUID().toString();
        return Mono.just(buildCanonico(productList))
                .flatMap(productosCanonico -> traceIn(productosCanonico)
                        .then(isValidIn(productosCanonico, traceId)));
    }

    private Mono<Canonico<ProductList>> traceIn(Canonico<ProductList> productosCanonico) {
        return traceabilitySender.emitTransactionInToElk(productosCanonico, StatusEnum.OK.getMessage(), OPERATION, "Request received successfully");
    }

    private Mono<Response> isValidIn(Canonico<ProductList> productosCanonico, String traceId) {
        return productosCanonico.getData().getError().isEmpty() && productosCanonico.getData().isValidIn()
                ? isValidTheNumberQueries(productosCanonico, traceId)
                : traceError(productosCanonico,traceId , StatusEnum.ERROR_NEGOCIO.getMessage(), ProductEnum.ERROR_ENTRY_OBJECT.getMessage(), OPERATION)
                        .thenReturn(Response.builder().errorMessages(ProductEnum.ERROR_ENTRY_OBJECT.getMessage()).build());
    }

    private Mono<Response> isValidTheNumberQueries(Canonico<ProductList> productosCanonico, String traceId) {
        return productosCanonico.getData().isTheSizeValid()
                ? productListProcess(productosCanonico, traceId)
                    .flatMap(response -> traceFinishProcess(response,traceId))
                : traceError(productosCanonico,traceId , StatusEnum.ERROR_NEGOCIO.getMessage(), ProductEnum.ERROR_SIZE_LIMIT.getMessage(), OPERATION)
                    .thenReturn(Response.builder().errorMessages(ProductEnum.ERROR_SIZE_LIMIT.getMessage()).build());
    }

    private Mono<Response> productListProcess(Canonico<ProductList> productosCanonico, String traceId) {
        return Flux.fromIterable(productosCanonico.getData().getProducts())
                .flatMap(product -> Boolean.TRUE.equals(redisUseCaching)
                        ? getProcessCache(product, traceId)
                        : getProduct(product, traceId))
                .collectList()
                .map(priceCoresList -> Response.builder()
                        .productResponses(priceCoresList)
                        .errorMessages("")
                        .build());
    }

    private Mono<ProductResponse> getProcessCache(Product product, String traceId){
        var newProduct= buildProduct(product);
        return getRedisCache(newProduct, traceId)
                .switchIfEmpty(Mono.defer(() -> getProduct(newProduct, traceId)
                        .flatMap(productResponse -> saveRedisCache(productResponse, traceId))))
                .onErrorResume(error -> traceError(newProduct, traceId , StatusEnum.ERROR_NEGOCIO.getMessage(), error.getMessage(), ProductEnum.GET_PRODUCT.getMessage())
                        .then(getProduct(newProduct, traceId)));
    }

    private Product buildProduct(Product product) {
        return product.toBuilder().dependence(product.getDependence().replaceFirst("^0+(?!$)", "")).build();
    }

    private Mono<ProductResponse> getRedisCache(Product product, String traceId){
        log.log(Level.INFO, "get price in redis, from: plu: "+ product.getPlu() + ", Dependence: "+ product.getDependence()+", traceId: "+traceId);
        return priceDataRedisRepository.getCachedProductResponse(product.getDependence(), product.getPlu())
                .flatMap(productResponse -> traceabilitySender
                        .emitTransactionOutToElk(buildCanonicalMessage(traceId, "OK", productResponse),
                                "Se obtiene la información de productos en redis, para la transacción: ".concat(traceId),
                                "search-in-redis")
                        .then(Mono.just(productResponse)));
    }

    private Mono<ProductResponse> getProduct(Product product,String traceId) {
        var newProduct= buildProduct(product);
        log.log(Level.INFO, "get price in MongoDB, from: plu: "+ newProduct.getPlu() + " Dependence: "+ newProduct.getDependence()+" traceId: "+traceId);
        return priceCoreMongoRepository.findProduct(newProduct)
                .flatMap(productResponse -> traceabilitySender
                        .emitTransactionOutToElk(buildCanonicalMessage(traceId, "OK", productResponse),
                                "Se obtiene la información de productos en mongoDB, para la transacción: ".concat(traceId),
                                "search-in-db")
                        .then(Mono.just(productResponse)))
                .onErrorResume(error -> error instanceof BusinessException
                        ? traceError(newProduct, traceId , StatusEnum.ERROR_NEGOCIO.getMessage(), error.toString(), ProductEnum.GET_PRODUCT.getMessage())
                            .then(Mono.empty())
                        : traceError(newProduct, traceId , StatusEnum.ERROR.getMessage(), error.toString(), ProductEnum.GET_PRODUCT.getMessage())
                            .then(Mono.empty()));
    }

    private Mono<ProductResponse> saveRedisCache(ProductResponse product, String traceId){
        log.log(Level.INFO, "save price in redis from: plu: "+ product.getPlu() + " Dependence: "+ product.getDependencia()+" traceId: "+traceId);
        return priceDataRedisRepository.saveProductResponseInCache(product)
                .timeout(Duration.ofMillis(redisResponseTimeOut))
                .flatMap(productResponse -> traceabilitySender
                        .emitTransactionOutToElk(buildCanonicalMessage(traceId, "OK", productResponse),
                                "Se guarda la información de productos en redis, para la transacción: ".concat(traceId),
                                "save-in-redis")
                        .then(Mono.just(productResponse)))
                .flatMap(value ->Mono.just(product));
    }

    private Mono<Void> traceError(Object object, String traceId, String status, String error, String operation) {
        log.log(Level.WARNING, operation.concat(ProductEnum.PROCESS.getMessage()), new String[]{traceId,
                ProductEnum.SERVICE.getMessage(), operation, object.toString()});
        return traceabilitySender.emitTransactionOutToElkError(
                traceabilitySender.buildCanonicalMessageForError(traceId, status, object), status,
                error, operation);
    }

    private Mono<Response> traceFinishProcess(Response data,
                                              String traceId) {
        log.log(Level.INFO, ProductEnum.PROCESS.getMessage(), new String[]{traceId,
                ProductEnum.SERVICE.getMessage(), ProductEnum.OUTPUT_MESSAGE.getMessage(), data.toString()});
        return Mono.just(buildCanonicalMessage(traceId, StatusEnum.OK.getMessage(), data))
                .flatMap(canonico -> traceOutApi(canonico, traceId, ProductEnum.OUTPUT_MESSAGE.getMessage()))
                .then(Mono.just(data));
    }

    private Mono<String> traceOutApi(Canonico canonico, String traceId, String operation) {
        return traceabilitySender.emitTransactionOutToElk(canonico, ProductEnum.FINISH_PROCESS.getMessage()
                        .concat(traceId), operation)
                .then(Mono.just(traceId));
    }
}
