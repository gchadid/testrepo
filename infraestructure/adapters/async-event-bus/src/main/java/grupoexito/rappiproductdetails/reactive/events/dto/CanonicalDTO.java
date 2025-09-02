package grupoexito.rappiproductdetails.reactive.events.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import grupoexito.rappiproductdetails.reactive.events.dto.data.ConfirmationDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CanonicalDTO {

    @JsonProperty("header")
    private HeaderDTO header;
    @JsonProperty("data")
    private ConfirmationDTO data;
}
