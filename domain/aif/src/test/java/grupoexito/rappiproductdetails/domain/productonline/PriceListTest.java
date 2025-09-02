package grupoexito.rappiproductdetails.domain.productonline;

import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class PriceListTest {


    // PriceList can be instantiated with a list of ProductResponse objects
    @Test
    public void test_instantiation_with_list() {
        List<ProductResponse> productList = new ArrayList<>();
        productList.add(new ProductResponse(123, "Dependencia", 10.0, 8.0, new Date(), ""));
        productList.add(new ProductResponse(456, "Dependencia", 20.0, 15.0, new Date(), ""));

        PriceList priceList = new PriceList(productList, null);

        assertNotNull(priceList.getProductOnlineList());
        assertEquals(2, priceList.getProductOnlineList().size());
        assertNull(priceList.getError());
    }

    // PriceList can be instantiated with an empty list of ProductResponse objects
    @Test
    public void test_instantiation_with_empty_list() {
        List<ProductResponse> productList = new ArrayList<>();

        PriceList priceList = new PriceList(productList, null);

        assertNotNull(priceList.getProductOnlineList());
        assertTrue(priceList.getProductOnlineList().isEmpty());
        assertNull(priceList.getError());
    }

    // PriceList can have a null error field
    @Test
    public void test_null_error_field() {
        List<ProductResponse> productList = new ArrayList<>();
        productList.add(new ProductResponse(123, "Dependencia", 10.0, 8.0, new Date(), ""));

        PriceList priceList = new PriceList(productList, null);

        assertNotNull(priceList.getProductOnlineList());
        assertEquals(1, priceList.getProductOnlineList().size());
        assertNull(priceList.getError());
    }

    // PriceList can be instantiated with a null list of ProductResponse objects
    @Test
    public void test_instantiation_with_null_list() {
        PriceList priceList = new PriceList(null, null);

        assertNull(priceList.getProductOnlineList());
        assertNull(priceList.getError());
    }

    // PriceList can return a null list of ProductResponse objects
    @Test
    public void test_return_null_list() {
        List<ProductResponse> productList = new ArrayList<>();
        productList.add(new ProductResponse(123, "Dependencia", 10.0, 8.0, new Date(), ""));

        PriceList priceList = new PriceList(productList, null);

        priceList.setProductOnlineList(null);

        assertNull(priceList.getProductOnlineList());
        assertNull(priceList.getError());
    }

    // PriceList can return a null error field
    @Test
    public void test_return_null_error_field() {
        List<ProductResponse> productList = new ArrayList<>();
        productList.add(new ProductResponse(123, "Dependencia", 10.0, 8.0, new Date(), ""));

        PriceList priceList = new PriceList(productList, null);

        priceList.setError(null);

        assertNotNull(priceList.getProductOnlineList());
        assertEquals(1, priceList.getProductOnlineList().size());
        assertNull(priceList.getError());
    }


}