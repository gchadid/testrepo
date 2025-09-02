package grupoexito.rappiproductdetails.reactive.events.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErrorModelDTO {
    private String description;
    private String code;
    private String type;
}