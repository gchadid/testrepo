package grupoexito.rappiproductdetails.domain.productonline;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ProductOnline {
    private String dateSinco;
    private String dependence;
    private Integer plu;
    private Double salePrice;
    private Double listPrice;
}
