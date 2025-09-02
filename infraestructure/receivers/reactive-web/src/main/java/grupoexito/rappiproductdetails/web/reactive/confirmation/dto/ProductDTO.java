package grupoexito.rappiproductdetails.web.reactive.confirmation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductDTO {

    @Schema(description = "id del producto", example = "116093")
    private int plu;
    @Schema(description = "dependecia del producto", example = "633")
    private String dependencia;
}
