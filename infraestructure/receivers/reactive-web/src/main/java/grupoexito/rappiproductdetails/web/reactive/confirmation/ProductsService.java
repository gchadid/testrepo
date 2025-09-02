package grupoexito.rappiproductdetails.web.reactive.confirmation;

import grupoexito.rappiproductdetails.controller.SearchProductsController;
import grupoexito.rappiproductdetails.domain.producto.response.Response;
import grupoexito.rappiproductdetails.web.reactive.confirmation.dto.ProductListDTO;
import grupoexito.rappiproductdetails.web.reactive.confirmation.dto.response.ProductResponseDTO;
import grupoexito.rappiproductdetails.web.reactive.confirmation.mapper.MapperToDomain;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.models.annotations.OpenAPI31;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Log
@Tag(name = "Api Precios Rappi")
@OpenAPI31
public class ProductsService {

    private final MapperToDomain mapperToDomain;
    private final SearchProductsController searchProductsController;
    @Autowired
    private final RateLimiterRegistry rateLimiterRegistry;


    @Operation(summary = "Consulta de precios de los productos", description = "Este endpoint solo requiere del campo pin y el idTransaccion")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Consulta de precios exitosa",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductResponseDTO.class)))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Consulta de precios sin existencias",
                    content = @Content(schema = @Schema(example = "[]"))
            )
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, path = "/productos")
    @RateLimiter(name = "externalServiceRateLimiter", fallbackMethod = "monoFallbackRateLimiter")
    public Mono<ResponseEntity<Object>> processConfirmationInput(@RequestBody ProductListDTO productListDTO) {
        return searchProductsController.initProcessInputProducts(mapperToDomain.mapInputToDomain(productListDTO))
                .flatMap(response -> response.getErrorMessages().isEmpty()
                        ? validateEmpty(response)
                        : getResponse(response.getErrorMessages(), null, HttpStatus.BAD_REQUEST))
                .onErrorResume(throwable -> getResponse(throwable.getMessage(), null, HttpStatus.INTERNAL_SERVER_ERROR));
    }

    private Mono<ResponseEntity<Object>> validateEmpty(Response response) {
        return response.getProductResponses().isEmpty()
                ? getResponse(response.getProductResponses(), null, HttpStatus.NOT_FOUND)
                : getResponse(response, HttpStatus.OK);
    }

    private Mono<ResponseEntity<Object>> getResponse(Object data, MultiValueMap<String, String> headers, HttpStatus status) {
        return Mono.just(new ResponseEntity(data, headers, status));
    }

    private Mono<ResponseEntity<Object>> getResponse(Response data, HttpStatus status) {
        return Flux.fromIterable(data.getProductResponses())
                .map(productResponse -> ProductResponseDTO.builder()
                        .plu(productResponse.getPlu())
                        .precioAnterior(productResponse.getListPrice())
                        .dependencia(String.format("%04d",Integer.parseInt(productResponse.getDependencia())))
                        .precioNuevo(productResponse.getSalePrice())
                        .fechaDeActualizacion(productResponse.getDateSinco())
                        .build())
                .collectList()
                .map(response -> ResponseEntity.status(status.value()).body(response));
    }

    @ExceptionHandler(value = {DecodingException.class})
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ResponseBody
    public Map<String, String> handleServiceCallException(DecodingException e) {
        Map<String, String> errMessages = new HashMap<>();
        errMessages.put("error", "DecodingException");
        errMessages.put("trace", "Parámetro inválido");
        errMessages.put("message", e.getCause().toString());
        return errMessages;
    }

    private Mono<ResponseEntity<Object>> monoFallbackRateLimiter(Exception ex) {
        log.info("Too Many Requests");
        return Mono.just(ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase()));
    }

}
