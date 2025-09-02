package grupoexito.rappiproductdetails.reactive.mapper;

import grupoexito.domain.canonico.Canonico;
import grupoexito.rappiproductdetails.reactive.dto.prouctonline.*;
import org.junit.Test;
import org.reactivecommons.utils.ObjectMapper;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ParserDataToEntityTest {

    @Test
    public void test_parseValidCanonicalDTOWithValidDataAndHeader() {
        CanonicalDTO canonicalDTO = CanonicalDTO.builder()
                .header(HeaderDTO.builder()
                        .transactionId("123")
                        .applicationId("app")
                        .hostname("localhost")
                        .user("user")
                        .transactionDate("2022-01-01T00:00:00")
                        .esb("esb")
                        .build())
                .data(PriceListDTO.builder()
                        .productOnlineDTOList(Collections.singletonList(ProductOnlineDTO.builder()
                                .line("line")
                                .salePrice(10.0)
                                .listPrice(20.0)
                                .strategy("strategy")
                                .typeOfTax("tax")
                                .topeUVT(1)
                                .uvtAbsoluteValue(2)
                                .idKey(IDKeyDTO.builder()
                                        .dependence("dep")
                                        .plu(123)
                                        .build())
                                .dateSinco("2022-01-01T00:00:00")
                                .build()))
                        .build())
                .build();

        ParserDataToEntity parser = new ParserDataToEntity(new ObjectMapper() {
            @Override
            public <T> T map(Object src, Class<T> target) {
                return null;
            }

            @Override
            public <T> T mapBuilder(Object src, Class<T> target) {
                return null;
            }
        });

        Canonico result = parser.buildCanonicalIn(canonicalDTO);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

        assertNotNull(result);
        assertNotNull(result.getHeader());
        assertNotNull(result.getData());
        assertEquals("123", result.getHeader().getTransactionId());
        assertEquals("app", result.getHeader().getApplicationId());
        assertEquals("localhost", result.getHeader().getHostname());
        assertEquals("user", result.getHeader().getUser());
        assertEquals(Date.from(LocalDateTime.parse("2022-01-01T00:00:00", formatter).atZone(ZoneId.systemDefault()).toInstant()), result.getHeader().getTransactionDate());
        assertEquals("esb", result.getHeader().getEsb());
    }
}