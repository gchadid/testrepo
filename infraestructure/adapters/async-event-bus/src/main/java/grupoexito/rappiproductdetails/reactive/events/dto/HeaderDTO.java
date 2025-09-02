package grupoexito.rappiproductdetails.reactive.events.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@Builder(toBuilder = true)
@AllArgsConstructor
public class HeaderDTO {
    private String transactionId;
    private Date transactionDate;
    private String applicationId;
    private String esb;
    private List<ErrorModelDTO> errors;
    private String hostname;
    private String user;
}
