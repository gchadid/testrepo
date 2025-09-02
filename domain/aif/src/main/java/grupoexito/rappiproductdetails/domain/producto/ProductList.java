package grupoexito.rappiproductdetails.domain.producto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ProductList {
    private List<Product> products;
    private String error;

    public boolean isTheSizeValid() {
        return products.size()<=10 && !products.isEmpty();
    }

    public boolean isValidIn() {
        return products != null && products.stream().allMatch(Product::isValidIn);
    }
}
