package grupoexito.rappiproductdetails.domain.common.ex;

import org.junit.Test;

import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

public class BusinessExceptionTest {


    @Test
    public void testExceptionDefer() {
        final Supplier<Throwable> defer = BusinessException.Type.DATA_INVALID.defer();
        assertThat(defer.get()).hasMessage("invalid input, object invalid  ");
        assertThat(((BusinessException)defer.get()).getCode()).isEqualTo("DATA_INVALID");
    }

    @Test
    public void testGetType() {
        final BusinessException badRequest = new BusinessException(BusinessException.Type.DATA_INVALID, "");
        assertThat(badRequest.getType()).isEqualTo(BusinessException.Type.DATA_INVALID);
    }
}