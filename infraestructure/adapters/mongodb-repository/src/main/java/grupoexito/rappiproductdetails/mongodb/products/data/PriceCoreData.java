package grupoexito.rappiproductdetails.mongodb.products.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "priceData")
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndex(name = "myCompoundIndex", def = "{ 'plu': 1, 'dependencia': 1}", unique = true)
public class PriceCoreData {
    @Id
    private ClavePrimaria id;
    private double listPrice;
    private double salePrice;
    private Date dateSinco;

}
