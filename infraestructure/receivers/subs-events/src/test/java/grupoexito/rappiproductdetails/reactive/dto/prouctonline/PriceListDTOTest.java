package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PriceListDTOTest {


    // Creating a new instance of PriceListDTO with a valid list of ProductOnlineDTOs should set the productOnlineDTOList field correctly.
    @Test
    public void test_creation_with_valid_list() {
        List<ProductOnlineDTO> productList = new ArrayList<>();
        productList.add(new ProductOnlineDTO("line1", 10.0, 20.0, "strategy1", "tax1", 100, 200, new IDKeyDTO(), "2021-01-01"));
        productList.add(new ProductOnlineDTO("line2", 15.0, 25.0, "strategy2", "tax2", 200, 300, new IDKeyDTO(), "2021-01-02"));

        PriceListDTO priceListDTO = PriceListDTO.builder().productOnlineDTOList(productList).build();

        assertNotNull(priceListDTO.getProductOnlineDTOList());
        assertEquals(productList, priceListDTO.getProductOnlineDTOList());
    }

    // The productOnlineDTOList field should be accessible and modifiable through the getter and setter methods.
    @Test
    public void test_getter_and_setter() {
        List<ProductOnlineDTO> productList = new ArrayList<>();
        productList.add(new ProductOnlineDTO("line1", 10.0, 20.0, "strategy1", "tax1", 100, 200, new IDKeyDTO(), "2021-01-01"));
        productList.add(new ProductOnlineDTO("line2", 15.0, 25.0, "strategy2", "tax2", 200, 300, new IDKeyDTO(), "2021-01-02"));

        PriceListDTO priceListDTO = new PriceListDTO();
        priceListDTO.setProductOnlineDTOList(productList);

        assertNotNull(priceListDTO.getProductOnlineDTOList());
        assertEquals(productList, priceListDTO.getProductOnlineDTOList());
    }

    // The @JsonProperty annotation should correctly map the "priceList" JSON property to the productOnlineDTOList field.
    @Test
    public void test_json_property_annotation() {
        List<ProductOnlineDTO> productList = new ArrayList<>();
        productList.add(new ProductOnlineDTO("line1", 10.0, 20.0, "strategy1", "tax1", 100, 200, new IDKeyDTO(), "2021-01-01"));
        productList.add(new ProductOnlineDTO("line2", 15.0, 25.0, "strategy2", "tax2", 200, 300, new IDKeyDTO(), "2021-01-02"));

        PriceListDTO priceListDTO = new PriceListDTO();
        priceListDTO.setProductOnlineDTOList(productList);

        ObjectMapper objectMapper = new ObjectMapper();
        String json = null;
        try {
            json = objectMapper.writeValueAsString(priceListDTO);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        assertNotNull(json);
        assertTrue(json.contains("\"priceList\""));
    }

    // Creating a new instance of PriceListDTO with an empty list of ProductOnlineDTOs should set the productOnlineDTOList field to an empty list.
    @Test
    public void test_creation_with_empty_list() {
        PriceListDTO priceListDTO = PriceListDTO.builder().productOnlineDTOList(new ArrayList<>()).build();

        assertNotNull(priceListDTO.getProductOnlineDTOList());
        assertTrue(priceListDTO.getProductOnlineDTOList().isEmpty());
    }

    // Creating a new instance of PriceListDTO with a list of ProductOnlineDTOs containing null elements should set the productOnlineDTOList field to a list containing null elements.
    @Test
    public void test_creation_with_list_containing_null_elements() {
        List<ProductOnlineDTO> productList = new ArrayList<>();
        productList.add(null);
        productList.add(new ProductOnlineDTO("line1", 10.0, 20.0, "strategy1", "tax1", 100, 200, new IDKeyDTO(), "2021-01-01"));

        PriceListDTO priceListDTO = PriceListDTO.builder().productOnlineDTOList(productList).build();

        assertNotNull(priceListDTO.getProductOnlineDTOList());
        assertEquals(productList, priceListDTO.getProductOnlineDTOList());
    }

}