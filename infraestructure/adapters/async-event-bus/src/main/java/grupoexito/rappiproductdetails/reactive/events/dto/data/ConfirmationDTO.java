package grupoexito.rappiproductdetails.reactive.events.dto.data;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConfirmationDTO {
    private String codAlmacen;
    private String idSalida;
    private String idEntrada;
    private String puesto;
    private String usuario;
    private List<LineaConfirmationDTO> listaLineas;
}
