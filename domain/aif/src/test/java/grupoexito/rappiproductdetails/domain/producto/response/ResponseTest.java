package grupoexito.rappiproductdetails.domain.producto.response;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ResponseTest {


    // Response object can be created with a list of ProductResponse objects and an empty error message.
    @Test
    public void test_response_with_product_responses_and_empty_error_message() {
        List<ProductResponse> productResponses = new ArrayList<>();
        String errorMessages = "";

        Response response = Response.builder()
                .productResponses(productResponses)
                .errorMessages(errorMessages)
                .build();

        assertEquals(productResponses, response.getProductResponses());
        assertEquals(errorMessages, response.getErrorMessages());
    }

    // Response object can be created with an empty list of ProductResponse objects and an error message.
    @Test
    public void test_response_with_empty_product_responses_and_error_message() {
        List<ProductResponse> productResponses = new ArrayList<>();
        String errorMessages = "Error message";

        Response response = Response.builder()
                .productResponses(productResponses)
                .errorMessages(errorMessages)
                .build();

        assertEquals(productResponses, response.getProductResponses());
        assertEquals(errorMessages, response.getErrorMessages());
    }

    // Response object can be created with a list of ProductResponse objects and an error message.
    @Test
    public void test_response_with_product_responses_and_error_message() {
        List<ProductResponse> productResponses = new ArrayList<>();
        productResponses.add(ProductResponse.builder().build());
        String errorMessages = "Error message";

        Response response = Response.builder()
                .productResponses(productResponses)
                .errorMessages(errorMessages)
                .build();

        assertEquals(productResponses, response.getProductResponses());
        assertEquals(errorMessages, response.getErrorMessages());
    }

    // Response object can be created with a ProductResponse object with null fields.
    @Test
    public void test_response_with_product_response_with_null_fields() {
        ProductResponse productResponse = ProductResponse.builder().build();

        Response response = Response.builder()
                .productResponses(Collections.singletonList(productResponse))
                .errorMessages("")
                .build();

        assertEquals(Collections.singletonList(productResponse), response.getProductResponses());
        assertEquals("", response.getErrorMessages());
    }

    // Response object can be created with a null ProductResponse object.
    @Test
    public void test_response_with_null_product_response() {
        Response response = Response.builder()
                .productResponses(Collections.singletonList(null))
                .errorMessages("")
                .build();

        assertEquals(Collections.singletonList(null), response.getProductResponses());
        assertEquals("", response.getErrorMessages());
    }

    // Response object can be created with a null list of ProductResponse objects and a ProductResponse object.
    @Test
    public void test_response_with_null_product_responses_and_product_response() {
        ProductResponse productResponse = ProductResponse.builder().build();

        Response response = Response.builder()
                .productResponses(null)
                .errorMessages("")
                .build();

        assertEquals(null, response.getProductResponses());
        assertEquals("", response.getErrorMessages());
    }

}