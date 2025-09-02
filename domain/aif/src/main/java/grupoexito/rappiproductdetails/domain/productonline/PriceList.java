package grupoexito.rappiproductdetails.domain.productonline;

import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class PriceList {
    private List<ProductResponse> productOnlineList;
    private String error;
}
