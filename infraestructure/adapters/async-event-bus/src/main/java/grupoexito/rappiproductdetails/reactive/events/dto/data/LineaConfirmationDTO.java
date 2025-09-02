package grupoexito.rappiproductdetails.reactive.events.dto.data;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LineaConfirmationDTO {
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private int lineaEntrada;
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private int lineaSalida;
    private String codArticulo;
    private int cantidad;
    private String idMatricula;
    private String lote;
    private String caducidad;
}
