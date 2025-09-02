package grupoexito.rappiproductdetails.domain.producto;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ProductEnumTest {
    @Test
    public void testProductEnumValues() {
        assertEquals(" TransactionId:{0}, ApplicationId:{1}, Operation = {2}, Data:{3}", ProductEnum.PROCESS.getMessage());
        assertEquals("rappi-product-details", ProductEnum.SERVICE.getMessage());
        assertEquals("Error en el mensaje de entrada", ProductEnum.ERROR_ENTRY_OBJECT.getMessage());
        assertEquals("Error en el tamaño de elementos", ProductEnum.ERROR_SIZE_LIMIT.getMessage());
        assertEquals("Se finalizó el proceso para la transaccion: ", ProductEnum.FINISH_PROCESS.getMessage());
        assertEquals("out-rappi-product-process", ProductEnum.OUTPUT_MESSAGE.getMessage());
        assertEquals("get-product", ProductEnum.GET_PRODUCT.getMessage());
    }
}