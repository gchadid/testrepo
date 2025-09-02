package grupoexito.rappiproductdetails.domain.producto;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ProductListTest {


    @Test
    public void test_createProductListWithProductsAndErrorMessage() {
        List<Product> products = new ArrayList<>();
        products.add(Product.builder().dependence("Dep1").plu(1).build());
        products.add(Product.builder().dependence("Dep2").plu(2).build());
        String error = "Error message";

        ProductList productList = new ProductList(products, error);

        assertNotNull(productList);
        assertEquals(products, productList.getProducts());
        assertEquals(error, productList.getError());
    }

    @Test
    public void test_checkSizeOfProductListIsValid() {
        List<Product> products = new ArrayList<>();
        products.add(Product.builder().dependence("Dep1").plu(1).build());
        products.add(Product.builder().dependence("Dep2").plu(2).build());

        ProductList productList = new ProductList(products, "");

        assertTrue(productList.isTheSizeValid());
    }

    @Test
    public void test_checkAllProductsAreValid() {
        List<Product> products = new ArrayList<>();
        products.add(Product.builder().dependence("Dep1").plu(1).build());
        products.add(Product.builder().dependence("Dep2").plu(2).build());

        ProductList productList = new ProductList(products, "");

        assertTrue(productList.isValidIn());
    }
}