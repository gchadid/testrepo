package grupoexito.rappiproductdetails.web.reactive.confirmation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ResponseDTO {
    private List<ProductResponseDTO> productResponseDTOS;
    private List<String> errorMessages;
}
