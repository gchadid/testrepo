package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class CanonicalDTOTest {


    // Test that a CanonicalDTO object can be successfully created with valid input data.
    @Test
    public void test_canonicalDTO_creation_with_valid_input_data() {
        HeaderDTO header = HeaderDTO.builder().transactionId("123").applicationId("456").hostname("localhost").user("testUser").transactionDate("2021-01-01").esb("testEsb").errors(new ArrayList<>()).build();

        PriceListDTO data = PriceListDTO.builder().productOnlineDTOList(new ArrayList<>()).build();

        CanonicalDTO canonicalDTO = CanonicalDTO.builder().header(header).data(data).build();

        assertNotNull(canonicalDTO);
        assertEquals(header, canonicalDTO.getHeader());
        assertEquals(data, canonicalDTO.getData());
    }

    // Test that the 'header' field of a CanonicalDTO object can be accessed and modified.
    @Test
    public void test_canonicalDTO_header_field_access_and_modification() {
        HeaderDTO header = HeaderDTO.builder().transactionId("123").applicationId("456").hostname("localhost").user("testUser").transactionDate("2021-01-01").esb("testEsb").errors(new ArrayList<>()).build();

        PriceListDTO data = PriceListDTO.builder().productOnlineDTOList(new ArrayList<>()).build();

        CanonicalDTO canonicalDTO = CanonicalDTO.builder().header(header).data(data).build();

        assertNotNull(canonicalDTO.getHeader());
        assertEquals(header, canonicalDTO.getHeader());

        HeaderDTO newHeader = HeaderDTO.builder().transactionId("789").applicationId("012").hostname("localhost").user("newUser").transactionDate("2021-02-01").esb("newEsb").errors(new ArrayList<>()).build();

        canonicalDTO.setHeader(newHeader);
        assertEquals(newHeader, canonicalDTO.getHeader());
    }

    // Test that the 'data' field of a CanonicalDTO object can be accessed and modified.
    @Test
    public void test_canonicalDTO_data_field_access_and_modification() {
        HeaderDTO header = HeaderDTO.builder().transactionId("123").applicationId("456").hostname("localhost").user("testUser").transactionDate("2021-01-01").esb("testEsb").errors(new ArrayList<>()).build();

        PriceListDTO data = PriceListDTO.builder().productOnlineDTOList(new ArrayList<>()).build();

        CanonicalDTO canonicalDTO = CanonicalDTO.builder().header(header).data(data).build();

        assertNotNull(canonicalDTO.getData());
        assertEquals(data, canonicalDTO.getData());

        PriceListDTO newData = PriceListDTO.builder().productOnlineDTOList(new ArrayList<>()).build();

        canonicalDTO.setData(newData);
        assertEquals(newData, canonicalDTO.getData());
    }

}