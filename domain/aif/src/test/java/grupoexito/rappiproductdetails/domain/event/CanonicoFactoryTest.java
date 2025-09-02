package grupoexito.rappiproductdetails.domain.event;


import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.canonico.ErrorModel;
import grupoexito.domain.canonico.Header;
import grupoexito.domain.common.ErrorEnum;
import org.junit.Test;

import java.util.Collections;
import java.util.Date;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

public class CanonicoFactoryTest implements CanonicoFactory {

    @Test
    public void testCanonicoFactory() {

        Canonico canonico = Canonico.builder()
                .header(Header.builder()
                        .transactionId(UUID.randomUUID().toString())
                        .applicationId("galys-confirmaciones-wms")
                        .hostname("galys-confirmaciones-wms")
                        .user("galys")
                        .transactionDate(new Date())
                        .errors(Collections.emptyList())
                        .build())
                .data("1")
                .build();

        assertEquals(canonico.getData(), buildCanonico("1").getData());
    }

    @Test
    public void testCanonicoBuild() {

        Canonico<String> canonico = Canonico.<String>builder()
                .header(Header.builder()
                        .transactionId("1")
                        .user("1")
                        .hostname("1")
                        .applicationId("1")
                        .transactionDate(null)
                        .errors(Collections.singletonList(ErrorModel.builder()
                                .code(ErrorEnum.Type.EXITOSO.getCode())
                                .type(ErrorEnum.Type.EXITOSO.getMessage())
                                .build()))
                        .build())
                .data("1")
                .build();

        assertEquals(canonico, buildCanonico(canonico, "1", ErrorEnum.Type.EXITOSO));
    }

    @Test
    public void testBuildCanonicalMessage() {

        String uuid = "12345";
        String status = "Ok";
        String data = "Sample Data";

        Canonico result = buildCanonicalMessage(uuid, status, data);


        assertEquals(uuid, result.getHeader().getTransactionId());
        assertEquals("rappi-product-details", result.getHeader().getApplicationId());
        assertEquals("rappi-product-details", result.getHeader().getHostname());
        assertEquals("rappi", result.getHeader().getUser());
        assertEquals(1, result.getHeader().getErrors().size());
        assertEquals(ErrorEnum.Type.ERROR_PARAMETROS_ENTRADA.getCode(),
                result.getHeader().getErrors().get(0).getCode());
        assertEquals(ErrorEnum.Type.ERROR_PARAMETROS_ENTRADA.getMessage(),
                result.getHeader().getErrors().get(0).getType());
    }
    @Test
    public void testBuildCanonicalMessageForError() {
        String uuid = "54321";
        String status = "ERROR DE NEGOCIO";
        String data = "Error Data";

        Canonico result = buildCanonicalMessageForError(uuid, status, data);

        assertEquals(uuid, result.getHeader().getTransactionId());
        assertEquals("rappi-product-details", result.getHeader().getApplicationId());
        assertEquals("rappi-product-details", result.getHeader().getHostname());
        assertEquals("rappi", result.getHeader().getUser());
        assertEquals(1, result.getHeader().getErrors().size());
        assertEquals(ErrorEnum.Type.ERROR_NEGOCIO.getCode(),
                result.getHeader().getErrors().get(0).getCode());
        assertEquals(ErrorEnum.Type.ERROR_NEGOCIO.getMessage(),
                result.getHeader().getErrors().get(0).getType());
        assertEquals(data, result.getData());
    }
}
