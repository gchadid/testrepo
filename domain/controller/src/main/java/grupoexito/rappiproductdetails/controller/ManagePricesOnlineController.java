package grupoexito.rappiproductdetails.controller;

import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.common.StatusEnum;
import grupoexito.rappiproductdetails.domain.event.CanonicoFactory;
import grupoexito.rappiproductdetails.domain.producto.ProductEnum;
import grupoexito.rappiproductdetails.domain.producto.gateway.PriceDataRedisRepository;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import grupoexito.rappiproductdetails.domain.productonline.PriceList;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

import static java.util.Objects.isNull;

@Log
@RequiredArgsConstructor
public class ManagePricesOnlineController implements CanonicoFactory {

    private final TraceabilitySender traceabilitySender;
    private final PriceDataRedisRepository priceDataRedisRepository;

    private final Integer redisResponseTimeOut;

    private final Boolean redisUseCaching;

    private static final String OPERATION = "process-update-products";

    public Mono<Void> processProducts(Canonico<PriceList> canonico) {
        String traceId= UUID.randomUUID().toString();
        return Mono.just(canonico)
                .flatMap(canonicoIn ->traceIn(canonicoIn)
                        .then(isValidIn(canonico, traceId)))
                .then(Mono.empty());
    }

    private Mono<Void> isValidIn(Canonico<PriceList> canonicoProduct, String traceId) {
        return isNull(canonicoProduct.getData().getError()) || ProductEnum.ERROR_IN_PARSING.getMessage().equals(canonicoProduct.getData().getError())
                ? productListProcess(canonicoProduct, traceId)
                : traceError(canonicoProduct, traceId, StatusEnum.ERROR_NEGOCIO.getMessage(), ProductEnum.ERROR_ENTRY_OBJECT.getMessage(), OPERATION)
                .then(Mono.empty());
    }


    private Mono<Void> productListProcess(Canonico<PriceList> productosCanonico, String traceId) {
        return Boolean.TRUE.equals(redisUseCaching)
                ? Flux.fromIterable(productosCanonico.getData().getProductOnlineList())
                    .flatMap(product -> saveRedisCache(product, traceId))
                    .collectList()
                .flatMap(list -> traceFinishProcess(list, traceId)
                        .then(Mono.empty()))
                : Mono.empty();
    }

    private Mono<ProductResponse> saveRedisCache(ProductResponse product, String traceId){
        log.log(Level.INFO, "save price in redis from: plu: "+ product.getPlu() + " Dependence: "+ product.getDependencia()+" traceId: "+traceId);
        return priceDataRedisRepository.saveProductResponseInCache(product)
                .timeout(Duration.ofMillis(redisResponseTimeOut))
                .flatMap(value ->Mono.just(product))
                .onErrorResume(error -> traceError(product, traceId , StatusEnum.ERROR_NEGOCIO.getMessage(), error.getMessage(), ProductEnum.SAVE_PRODUCT.getMessage())
                        .then(Mono.empty()));
    }


    private Mono<Canonico<PriceList>> traceIn(Canonico<PriceList> productosCanonico) {
        return traceabilitySender.emitTransactionInToElk(productosCanonico, StatusEnum.OK.getMessage(), OPERATION, "Request received successfully");
    }

    private Mono<List<ProductResponse>> traceFinishProcess(List<ProductResponse> data,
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

    private Mono<Void> traceError(Object object, String traceId, String status, String error, String operation) {
        log.log(Level.WARNING, operation.concat(ProductEnum.PROCESS.getMessage()), new String[]{traceId,
                ProductEnum.SERVICE.getMessage(), operation, object.toString()});
        return traceabilitySender.emitTransactionOutToElkError(
                traceabilitySender.buildCanonicalMessageForError(traceId, status, object), status,
                error, operation);
    }

}
