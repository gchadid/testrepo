package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class HeaderDTOTest {


    // Creating a new instance of HeaderDTO with valid input data should succeed.
    @Test
    public void test_creation_with_valid_input_data() {
        HeaderDTO header = HeaderDTO.builder()
                .transactionId("123")
                .applicationId("456")
                .hostname("localhost")
                .user("testUser")
                .transactionDate("2021-01-01")
                .esb("testEsb")
                .errors(new ArrayList<>())
                .build();

        assertNotNull(header);
        assertEquals("123", header.getTransactionId());
        assertEquals("456", header.getApplicationId());
        assertEquals("localhost", header.getHostname());
        assertEquals("testUser", header.getUser());
        assertEquals("2021-01-01", header.getTransactionDate());
        assertEquals("testEsb", header.getEsb());
        assertEquals(new ArrayList<>(), header.getErrors());
    }

    // Accessing any field of a HeaderDTO instance should return the expected value.
    @Test
    public void test_field_access() {
        HeaderDTO header = HeaderDTO.builder()
                .transactionId("123")
                .applicationId("456")
                .hostname("localhost")
                .user("testUser")
                .transactionDate("2021-01-01")
                .esb("testEsb")
                .errors(new ArrayList<>())
                .build();

        assertEquals("123", header.getTransactionId());
        assertEquals("456", header.getApplicationId());
        assertEquals("localhost", header.getHostname());
        assertEquals("testUser", header.getUser());
        assertEquals("2021-01-01", header.getTransactionDate());
        assertEquals("testEsb", header.getEsb());
        assertEquals(new ArrayList<>(), header.getErrors());
    }

    // Modifying any field of a HeaderDTO instance should succeed and reflect the new value.
    @Test
    public void test_field_modification() {
        HeaderDTO header = HeaderDTO.builder()
                .transactionId("123")
                .applicationId("456")
                .hostname("localhost")
                .user("testUser")
                .transactionDate("2021-01-01")
                .esb("testEsb")
                .errors(new ArrayList<>())
                .build();

        header.setTransactionId("789");
        header.setApplicationId("012");
        header.setHostname("newHost");
        header.setUser("newUser");
        header.setTransactionDate("2021-02-01");
        header.setEsb("newEsb");
        header.setErrors(new ArrayList<>());

        assertEquals("789", header.getTransactionId());
        assertEquals("012", header.getApplicationId());
        assertEquals("newHost", header.getHostname());
        assertEquals("newUser", header.getUser());
        assertEquals("2021-02-01", header.getTransactionDate());
        assertEquals("newEsb", header.getEsb());
        assertEquals(new ArrayList<>(), header.getErrors());
    }


}