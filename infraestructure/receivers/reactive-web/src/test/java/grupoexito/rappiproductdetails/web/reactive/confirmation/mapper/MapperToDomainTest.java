package grupoexito.rappiproductdetails.web.reactive.confirmation.mapper;

import grupoexito.rappiproductdetails.domain.producto.ProductList;
import grupoexito.rappiproductdetails.web.reactive.confirmation.dto.ProductDTO;
import grupoexito.rappiproductdetails.web.reactive.confirmation.dto.ProductListDTO;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class MapperToDomainTest {
    private MapperToDomain mapper;

    @Before
    public void setUp() {
        mapper = new MapperToDomain();
    }

    @Test
    public void testMapInputToDomain() {
        ProductDTO productDTO1 = new ProductDTO(121, "Dep1");
        ProductDTO productDTO2 = new ProductDTO(212, "Dep2");
        ProductListDTO productListDTO = new ProductListDTO(List.of(productDTO1, productDTO2));

        ProductList result = mapper.mapInputToDomain(productListDTO);

        assertNotNull(result);
        assertEquals(2, result.getProducts().size());
        assertEquals("", result.getError());
    }

    @Test
    public void testMapInputToDomainWithEmptyList() {
        ProductListDTO productListDTO = new ProductListDTO(Collections.emptyList());

        ProductList result = mapper.mapInputToDomain(productListDTO);

        assertNotNull(result);
        assertEquals(0, result.getProducts().size());
        assertEquals("", result.getError());
    }
}



