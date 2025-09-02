package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class HeaderDTO {
    private String transactionId;
    private String applicationId;
    private String hostname;
    private String user;
    private String transactionDate;
    private String esb;
    private List<ErrorModelDTO> errors;
}
