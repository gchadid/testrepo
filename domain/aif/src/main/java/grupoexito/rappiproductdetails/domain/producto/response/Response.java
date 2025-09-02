package grupoexito.rappiproductdetails.domain.producto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder(toBuilder = true)
public class Response {
    private List<ProductResponse> productResponses;
    private String errorMessages;
}
