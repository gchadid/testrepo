package grupoexito.rappiproductdetails;


import grupoexito.rappiproductdetails.controller.TraceabilitySender;
import grupoexito.rappiproductdetails.domain.common.CustomEventsGateway;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.reactivecommons.utils.ObjectMapperImp;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class ControllerConfigTest {

    @InjectMocks
    private ControllerConfig controllerConfig;

    @Mock
    private TraceabilitySender traceabilitySender;


    @Mock
    private CustomEventsGateway customEventsGateway;





    @Test
    public void objectMapper() {
        assertThat(controllerConfig.objectMapper())
                .isInstanceOf(ObjectMapperImp.class);
    }

    @Test
    public void traceabilitySender() {
        assertThat(controllerConfig.traceabilitySender(customEventsGateway, "", ""))
                .isInstanceOf(TraceabilitySender.class);
    }

}
