package grupoexito.rappiproductdetails.domain.producto.response;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class ProductResponseTest {


    // can be created with valid parameters
    @Test
    public void test_create_with_valid_parameters() {
        ProductResponse productResponse = ProductResponse.builder()
                .plu(1)
                .dependencia("Test")
                .listPrice(10.0)
                .salePrice(8.0)
                .dateSinco(new Date())
                .build();

        assertEquals(1, productResponse.getPlu());
        assertEquals("Test", productResponse.getDependencia());
        assertEquals(10.0, productResponse.getListPrice(), 0.0);
        assertEquals(8.0, productResponse.getSalePrice(), 0.0);
        assertNotNull(productResponse.getDateSinco());
    }

    // can be created with null parameters
    @Test
    public void test_create_with_null_parameters() {
        ProductResponse productResponse = ProductResponse.builder()
                .plu(0)
                .dependencia(null)
                .listPrice(null)
                .salePrice(null)
                .dateSinco(null)
                .build();

        assertNull(productResponse.getDependencia());
        assertNull(productResponse.getListPrice());
        assertNull(productResponse.getSalePrice());
        assertNull(productResponse.getDateSinco());
    }

    // can be created with empty parameters
    @Test
    public void test_create_with_empty_parameters() {
        ProductResponse productResponse = ProductResponse.builder().build();

        assertEquals(0, productResponse.getPlu());
        assertNull(productResponse.getDependencia());
        assertNull(productResponse.getListPrice());
        assertNull(productResponse.getSalePrice());
        assertNull(productResponse.getDateSinco());
    }

    // plu can be set to maximum integer value
    @Test
    public void test_plu_maximum_integer_value() {
        ProductResponse productResponse = ProductResponse.builder()
                .plu(Integer.MAX_VALUE)
                .build();

        assertEquals(Integer.MAX_VALUE, productResponse.getPlu());
    }

    // dependencia can be set to maximum string length
    @Test
    public void test_dependencia_maximum_string_length() {
        String dependencia = "a".repeat(255);
        ProductResponse productResponse = ProductResponse.builder()
                .dependencia(dependencia)
                .build();

        assertEquals(dependencia, productResponse.getDependencia());
    }

    // listPrice can be set to maximum double value
    @Test
    public void test_listPrice_maximum_double_value() {
        double listPrice = Double.MAX_VALUE;
        ProductResponse productResponse = ProductResponse.builder()
                .listPrice(listPrice)
                .build();

        assertEquals(listPrice, productResponse.getListPrice(), 0.0);
    }


}