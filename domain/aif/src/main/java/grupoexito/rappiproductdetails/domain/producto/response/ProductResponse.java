package grupoexito.rappiproductdetails.domain.producto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse {
    private int plu;
    private String dependencia;
    private Double listPrice;
    private Double salePrice;
    private Date dateSinco;
    private String responseTime;
}
