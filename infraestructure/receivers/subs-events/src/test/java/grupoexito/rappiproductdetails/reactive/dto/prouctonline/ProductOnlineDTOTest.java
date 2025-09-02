package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import org.junit.Test;

import static org.junit.Assert.*;

public class ProductOnlineDTOTest {


    // Verify that a ProductOnlineDTO object can be created with valid input parameters
    @Test
    public void test_creation_with_valid_input_parameters() {
        ProductOnlineDTO product = new ProductOnlineDTO("line1", 10.0, 20.0, "strategy1", "tax1", 100, 200, new IDKeyDTO(), "2021-01-01");
        assertNotNull(product);
        assertEquals("line1", product.getLine());
        assertEquals(10.0, product.getSalePrice(), 0.0);
        assertEquals(20.0, product.getListPrice(), 0.0);
        assertEquals("strategy1", product.getStrategy());
        assertEquals("tax1", product.getTypeOfTax());
        assertEquals(100, product.getTopeUVT());
        assertEquals(200, product.getUvtAbsoluteValue());
        assertNotNull(product.getIdKey());
        assertEquals("2021-01-01", product.getDateSinco());
    }

    // Verify that a ProductOnlineDTO object can be created with null input parameters
    @Test
    public void test_creation_with_null_input_parameters() {
        ProductOnlineDTO product = new ProductOnlineDTO(null, null, null, null, null, 0, 0, null, null);
        assertNotNull(product);
        assertNull(product.getLine());
        assertNull(product.getSalePrice());
        assertNull(product.getListPrice());
        assertNull(product.getStrategy());
        assertNull(product.getTypeOfTax());
        assertEquals(0, product.getTopeUVT());
        assertEquals(0, product.getUvtAbsoluteValue());
        assertNull(product.getIdKey());
        assertNull(product.getDateSinco());
    }

    // Verify that a ProductOnlineDTO object can be created with default input parameters
    @Test
    public void test_creation_with_default_input_parameters() {
        ProductOnlineDTO product = new ProductOnlineDTO();
        assertNotNull(product);
        assertNull(product.getLine());
        assertNull(product.getSalePrice());
        assertNull(product.getListPrice());
        assertNull(product.getStrategy());
        assertNull(product.getTypeOfTax());
        assertEquals(0, product.getTopeUVT());
        assertEquals(0, product.getUvtAbsoluteValue());
        assertNull(product.getIdKey());
        assertNull(product.getDateSinco());
    }

}