package grupoexito.rappiproductdetails.domain.producto;

import lombok.Getter;

@Getter
public enum ProductEnum {
    PROCESS(" TransactionId:{0}, ApplicationId:{1}, Operation = {2}, Data:{3}"),
    SERVICE("rappi-product-details"),
    ERROR_IN_PARSING("Error en parametros de entrada"),
    ERROR_ENTRY_OBJECT("Error en el mensaje de entrada"),
    ERROR_SIZE_LIMIT("Error en el tamaño de elementos"),
    FINISH_PROCESS("Se finalizó el proceso para la transaccion: "),
    OUTPUT_MESSAGE("out-rappi-product-process"),
    GET_PRODUCT("get-product"),
    SAVE_PRODUCT("save-product");

    private final String message;

    ProductEnum(String message) {
        this.message = message;
    }
}
