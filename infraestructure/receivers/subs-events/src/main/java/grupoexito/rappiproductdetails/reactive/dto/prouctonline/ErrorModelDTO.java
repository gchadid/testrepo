package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErrorModelDTO {
    private String code;
    private String type;
    private String description;
}
