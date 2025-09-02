package grupoexito.rappiproductdetails.domain.productonline;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ProductOnlineTest {


    // Create a new instance of ProductOnline with valid parameters and verify that all fields are correctly set
    @Test
    public void test_valid_parameters() {
        ProductOnline product = ProductOnline.builder()
                .dateSinco("2021-01-01")
                .dependence("Dependence A")
                .plu(12345)
                .salePrice(9.99)
                .listPrice(14.99)
                .build();

        assertEquals("2021-01-01", product.getDateSinco());
        assertEquals("Dependence A", product.getDependence());
        assertEquals(Integer.valueOf(12345), product.getPlu());
        assertEquals(Double.valueOf(9.99), product.getSalePrice());
        assertEquals(Double.valueOf(14.99), product.getListPrice());
    }

    // Create a new instance of ProductOnline with null values and verify that all fields are null
    @Test
    public void test_null_values() {
        ProductOnline product = new ProductOnline();

        assertNull(product.getDateSinco());
        assertNull(product.getDependence());
        assertNull(product.getPlu());
        assertNull(product.getSalePrice());
        assertNull(product.getListPrice());
    }

    // Create a new instance of ProductOnline with empty strings and verify that all fields are empty
    @Test
    public void test_empty_strings() {
        ProductOnline product = ProductOnline.builder()
                .dateSinco("")
                .dependence("")
                .plu(0)
                .salePrice(0.0)
                .listPrice(0.0)
                .build();

        assertEquals("", product.getDateSinco());
        assertEquals("", product.getDependence());
        assertEquals(Integer.valueOf(0), product.getPlu());
        assertEquals(Double.valueOf(0.0), product.getSalePrice());
        assertEquals(Double.valueOf(0.0), product.getListPrice());
    }

}