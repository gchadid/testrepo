package grupoexito.rappiproductdetails.web.reactive.confirmation.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ProductResponseDTO {
    @Schema(description = "id del producto", example = "116093")
    private int plu;
    @Schema(description = "dependecia del producto", example = "633")
    private String dependencia;
    @Schema(description = "Precio venta del producto", example = "9700.0")
    private Double precioNuevo;
    @Schema(description = "Precio anterior del producto", example = "8500.0")
    private Double precioAnterior;
    @Schema(description = "Fecha de actualizacion del precio del producto", example = "2023-08-17T17:25:05.000+00:00")
    private Date fechaDeActualizacion;
}
