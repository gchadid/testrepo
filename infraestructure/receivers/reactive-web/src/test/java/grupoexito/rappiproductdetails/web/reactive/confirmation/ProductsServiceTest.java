package grupoexito.rappiproductdetails.web.reactive.confirmation;

import grupoexito.rappiproductdetails.controller.SearchProductsController;
import grupoexito.rappiproductdetails.domain.producto.Product;
import grupoexito.rappiproductdetails.domain.producto.ProductList;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import grupoexito.rappiproductdetails.domain.producto.response.Response;
import grupoexito.rappiproductdetails.web.reactive.confirmation.dto.ProductDTO;
import grupoexito.rappiproductdetails.web.reactive.confirmation.dto.ProductListDTO;
import grupoexito.rappiproductdetails.web.reactive.confirmation.mapper.MapperToDomain;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.codec.DecodingException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductsServiceTest {
    private static final String TEST = "Test";
    @InjectMocks
    private ProductsService productsService;
    @Mock
    private MapperToDomain mapperToDomain;
    @Mock
    private SearchProductsController searchProductsController;
    private ProductListDTO productListDTO;
    private ProductDTO productDTO;
    private ProductList productList;
    private Product product;
    private ProductResponse productResponse;
    private Response response;
    private Response responseError;
    private Response responseNotFound;

    @Before
    public void setUp() throws Exception {
        productDTO = ProductDTO.builder()
                .plu(1)
                .dependencia(TEST)
                .build();
        productListDTO = ProductListDTO.builder()
                .productDTOList(Collections.singletonList(productDTO))
                .build();
        product = Product.builder()
                .plu(1)
                .dependence(TEST)
                .build();
        productList = ProductList.builder()
                .products(Collections.singletonList(product))
                .build();

        productResponse = ProductResponse.builder()
                .plu(1)
                .salePrice(1D)
                .listPrice(1D)
                .dependencia(TEST)
                .dateSinco(Date.from(Instant.parse("2023-12-03T10:15:30.00Z")))
                .build();
        response = Response.builder()
                .productResponses(List.of(productResponse))
                .errorMessages("")
                .build();
        responseError = Response.builder()
                .productResponses(List.of())
                .errorMessages("Error")
                .build();
        responseNotFound = Response.builder()
                .productResponses(List.of())
                .errorMessages("")
                .build();
    }

    @Test
    public void processConfirmationInputSuccessTest() {
        Mockito.when(mapperToDomain.mapInputToDomain(any())).thenReturn(productList);
        Mockito.when(searchProductsController.initProcessInputProducts(any()))
                .thenReturn(Mono.just(response));

        StepVerifier.create(productsService.processConfirmationInput(productListDTO))
                .expectNextCount(1)
                .verifyComplete();

        verify(mapperToDomain, times(1)).mapInputToDomain(any());
        verify(searchProductsController, times(1)).initProcessInputProducts(any());
    }

    @Test
    public void processConfirmationInputErrorTest() {
        Mockito.when(mapperToDomain.mapInputToDomain(any())).thenReturn(productList);
        Mockito.when(searchProductsController.initProcessInputProducts(any()))
                .thenReturn(Mono.just(responseError));

        StepVerifier.create(productsService.processConfirmationInput(productListDTO))
                .expectNextCount(1)
                .verifyComplete();

        verify(mapperToDomain, times(1)).mapInputToDomain(any());
        verify(searchProductsController, times(1)).initProcessInputProducts(any());
    } @Test
    public void processConfirmationInputNotFoundTest() {
        Mockito.when(mapperToDomain.mapInputToDomain(any())).thenReturn(productList);
        Mockito.when(searchProductsController.initProcessInputProducts(any()))
                .thenReturn(Mono.just(responseNotFound));

        StepVerifier.create(productsService.processConfirmationInput(productListDTO))
                .expectNextCount(1)
                .verifyComplete();

        verify(mapperToDomain, times(1)).mapInputToDomain(any());
        verify(searchProductsController, times(1)).initProcessInputProducts(any());
    }

    @Test
    public void handleServiceCallExceptionTest() {

        DecodingException decodingException = new DecodingException("Mensaje de error", new RuntimeException("Causa de la excepcion"));


        Map<String, String> result = productsService.handleServiceCallException(decodingException);

        assertEquals("DecodingException", result.get("error"));
        assertEquals("Parámetro inválido", result.get("trace"));
        assertEquals("java.lang.RuntimeException: Causa de la excepcion", result.get("message"));
    }

}