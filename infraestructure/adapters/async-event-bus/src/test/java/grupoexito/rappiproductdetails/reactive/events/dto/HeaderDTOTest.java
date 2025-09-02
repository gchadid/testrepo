package grupoexito.rappiproductdetails.reactive.events.dto;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class HeaderDTOTest {

    @Test
    public void test_createValidHeaderDTO() {
        Date transactionDate = new Date();
        List<ErrorModelDTO> errors = new ArrayList<>();
        errors.add(new ErrorModelDTO("description", "code", "type"));

        HeaderDTO headerDTO = new HeaderDTO("transactionId", transactionDate, "applicationId", "esb", errors, "hostname", "user");

        assertEquals("transactionId", headerDTO.getTransactionId());
        assertEquals(transactionDate, headerDTO.getTransactionDate());
        assertEquals("applicationId", headerDTO.getApplicationId());
        assertEquals("esb", headerDTO.getEsb());
        assertEquals(errors, headerDTO.getErrors());
        assertEquals("hostname", headerDTO.getHostname());
        assertEquals("user", headerDTO.getUser());
    }
}