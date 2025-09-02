package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductOnlineDTO {
    private String line;
    private Double salePrice;
    private Double listPrice;
    private String strategy;
    private String typeOfTax;
    private long topeUVT;
    private long uvtAbsoluteValue;
    private IDKeyDTO idKey;
    private String dateSinco;
}