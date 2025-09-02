package grupoexito.rappiproductdetails.domain.event;


import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.canonico.ErrorModel;
import grupoexito.domain.canonico.Header;
import grupoexito.domain.common.ErrorEnum;

import java.util.Collections;
import java.util.Date;
import java.util.UUID;

public interface CanonicoFactory {

    default <T> Canonico<T> buildCanonico(T data) {

        return Canonico.<T>builder()
                .header(Header.builder()
                        .transactionId(UUID.randomUUID().toString())
                        .applicationId("galys-confirmaciones-wms")
                        .hostname("galys-confirmaciones-wms")
                        .user("galys")
                        .transactionDate(new Date())
                        .errors(Collections.emptyList())
                        .build())
                .data(data)
                .build();
    }

    default <D, T> Canonico<T> buildCanonico(Canonico<D> canonico, T data, ErrorEnum.Type status) {

        return Canonico.<T>builder()
                .header(Header.builder()
                        .transactionId(canonico.getHeader().getTransactionId())
                        .applicationId(canonico.getHeader().getApplicationId())
                        .hostname(canonico.getHeader().getHostname())
                        .user(canonico.getHeader().getUser())
                        .transactionDate(canonico.getHeader().getTransactionDate())
                        .errors(Collections.singletonList(ErrorModel.builder()
                                .code(status.getCode())
                                .type(status.getMessage())
                                .build()))
                        .build())
                .data(data)
                .build();
    }

    default <T> Canonico buildCanonicalMessage(String uuid, String status, T data) {

        return Canonico.builder()
                .header(
                        Header.builder()
                                .transactionId(uuid)
                                .applicationId("rappi-product-details")
                                .hostname("rappi-product-details")
                                .user("rappi")
                                .transactionDate(new Date())
                                .errors(Collections.singletonList(ErrorModel.builder()
                                        .code(status.equals(Enum.OK.message) ?
                                                ErrorEnum.Type.EXITOSO.getCode()
                                                : ErrorEnum.Type.ERROR_PARAMETROS_ENTRADA.getCode())
                                        .type(status.equals(Enum.OK.message) ?
                                                ErrorEnum.Type.EXITOSO.getMessage()
                                                : ErrorEnum.Type.ERROR_PARAMETROS_ENTRADA.getMessage())
                                        .build()))
                                .build()
                )
                .data(data).build();

    }

    default <T> Canonico buildCanonicalMessageForError(String uuid, String status, T data) {

        return Canonico.builder()
                .header(Header.builder()
                        .transactionId(uuid)
                        .applicationId("rappi-product-details")
                        .hostname("rappi-product-details")
                        .user("rappi")
                        .transactionDate(new Date())
                        .errors(Collections.singletonList(ErrorModel.builder()
                                .code(status.equals(Enum.ERROR_NEGOCIO.message) ?
                                        ErrorEnum.Type.ERROR_NEGOCIO.getCode()
                                        : ErrorEnum.Type.ERROR_TECNICO.getCode())
                                .type(status.equals(Enum.ERROR_NEGOCIO.message) ?
                                        ErrorEnum.Type.ERROR_NEGOCIO.getMessage()
                                        : ErrorEnum.Type.ERROR_TECNICO.getMessage())
                                .build()))
                        .build()
                )
                .data(data).build();

    }

    enum Enum {
        OK("OK"),
        ERROR_NEGOCIO("ERROR DE NEGOCIO");

        private final String message;

        Enum(String message) {
            this.message = message;
        }

    }
}

