package grupoexito.rappiproductdetails.domain.confirmation;

import grupoexito.rappiproductdetails.domain.producto.Product;
import grupoexito.rappiproductdetails.domain.producto.ProductList;
import org.assertj.core.api.Assertions;
import org.junit.Test;

import java.util.List;

public class algoTest {

    @Test
    public void algo(){
        Product product1 = Product.builder().plu(1).dependence("").build();
        Product product2 =Product.builder().plu(2).dependence("").build();
        ProductList productList = ProductList.builder().products(List.of(product1,product2)).build();

        Assertions.assertThat(productList.isValidIn()).isFalse();
    }
}
