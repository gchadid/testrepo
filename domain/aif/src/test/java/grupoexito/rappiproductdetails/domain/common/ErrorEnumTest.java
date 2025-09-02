package grupoexito.rappiproductdetails.domain.common;


import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ErrorEnumTest {

    @Test
    public void buildErrorEnumTest() {
        final ErrorEnum.Type errorNegocio = ErrorEnum.Type.ERROR_NEGOCIO;
        final ErrorEnum.Type errorTecnico = ErrorEnum.Type.ERROR_TECNICO;
        final ErrorEnum.Type exitoso = ErrorEnum.Type.EXITOSO;

        assertThat(errorNegocio.getCode()).isEqualTo(ErrorEnum.Type.ERROR_NEGOCIO.getCode());
        assertThat(errorNegocio.getMessage()).isEqualTo(ErrorEnum.Type.ERROR_NEGOCIO.getMessage());

        assertThat(errorTecnico).isEqualTo(ErrorEnum.Type.ERROR_TECNICO);
        assertThat(errorTecnico).isEqualTo(ErrorEnum.Type.ERROR_TECNICO);

        assertThat(exitoso).isEqualTo(ErrorEnum.Type.EXITOSO);
        assertThat(exitoso).isEqualTo(ErrorEnum.Type.EXITOSO);

    }

}