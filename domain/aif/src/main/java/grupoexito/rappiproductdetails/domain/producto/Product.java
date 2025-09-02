package grupoexito.rappiproductdetails.domain.producto;

import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

@Data
@Builder(toBuilder = true)
public class Product {
    @NonNull
    private String dependence;
    @NonNull
    private int plu;
    private String dateSinco;
    private Double salePrice;
    private Double listPrice;

    public boolean isValidIn() {
        return !dependence.isEmpty();
    }
}
