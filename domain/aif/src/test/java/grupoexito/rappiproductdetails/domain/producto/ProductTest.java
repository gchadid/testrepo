package grupoexito.rappiproductdetails.domain.producto;

import org.junit.Test;

import static org.junit.Assert.*;

public class ProductTest {

    @Test
    public void test_createProductWithRequiredFields() {
        Product product = Product.builder()
                .dependence("Dep1")
                .plu(1)
                .build();

        assertNotNull(product);
        assertEquals("Dep1", product.getDependence());
        assertEquals(1, product.getPlu());
        assertNull(product.getDateSinco());
        assertNull(product.getSalePrice());
        assertNull(product.getListPrice());
    }

    @Test
    public void test_createProductWithAllFields() {
        Product product = Product.builder()
                .dependence("Dep1")
                .plu(1)
                .dateSinco("2023-12-03T10:15:30.00Z")
                .salePrice(1.0)
                .listPrice(2.0)
                .build();

        assertNotNull(product);
        assertEquals("Dep1", product.getDependence());
        assertEquals(1, product.getPlu());
        assertEquals("2023-12-03T10:15:30.00Z", product.getDateSinco());
        assertEquals(1.0, product.getSalePrice(), 0.001);
        assertEquals(2.0, product.getListPrice(), 0.001);
    }

    @Test
    public void test_isValidInWithNonEmptyDependence() {
        Product product = Product.builder()
                .dependence("Dep1")
                .plu(1)
                .build();

        assertTrue(product.isValidIn());
    }

    @Test(expected = NullPointerException.class)
    public void test_createProductWithNullDependence() {
        Product product = Product.builder()
                .dependence(null)
                .plu(1)
                .build();
    }
}