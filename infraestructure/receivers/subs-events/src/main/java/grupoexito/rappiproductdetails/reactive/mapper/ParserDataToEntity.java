package grupoexito.rappiproductdetails.reactive.mapper;

import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.canonico.ErrorModel;
import grupoexito.domain.canonico.Header;
import grupoexito.domain.common.ErrorEnum;
import grupoexito.rappiproductdetails.domain.common.ObjectMapperDomain;
import grupoexito.rappiproductdetails.domain.producto.ProductList;
import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import grupoexito.rappiproductdetails.domain.productonline.PriceList;
import grupoexito.rappiproductdetails.reactive.dto.prouctonline.CanonicalDTO;
import grupoexito.rappiproductdetails.reactive.dto.prouctonline.HeaderDTO;
import grupoexito.rappiproductdetails.reactive.dto.prouctonline.PriceListDTO;
import grupoexito.rappiproductdetails.reactive.dto.prouctonline.ProductOnlineDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Log
@Component
@RequiredArgsConstructor
@SuppressWarnings("unchecked")
public class ParserDataToEntity implements ObjectMapperDomain {

    private final ObjectMapper mapper;
    private static final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS";
    private static final String DATE_FORMAT_START_WITHOUT_MS = "yyyy-MM-dd'T'HH:mm:ss";
    private static final String ERROR_IN_PARSING = "ERROR IN PARSING: INVALID JSON STRUCTURE";
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private Header buildErrorHeader(HeaderDTO header) {
        return nonNull(header) ? buildObjectHeader(header) :
                Header.builder()
                        .transactionId(UUID.randomUUID().toString())
                        .build();
    }

    public Canonico buildCanonicalIn(CanonicalDTO canonicalDTO) {
        try {
            return Canonico.builder()
                    .header(buildObjectHeader(canonicalDTO.getHeader()))
                    .data(buildObjectDataList(canonicalDTO.getData()))
                    .build();
        } catch (Exception e) {
            log.log(Level.INFO, "Error en parseo: Estructura Json invalida");
            return buildPublishErrorCanonical(canonicalDTO, e);
        }
    }

    private Canonico buildPublishErrorCanonical(CanonicalDTO canonicoDTO, Exception e) {
        return Canonico.builder()
                .header(buildErrorHeader(Objects.isNull(canonicoDTO) ? null : canonicoDTO.getHeader())
                        .toBuilder()
                        .errors(Collections.singletonList(ErrorModel.builder()
                                .type(ErrorEnum.Type.ERROR_PARAMETROS_ENTRADA.getMessage())
                                .code(ErrorEnum.Type.ERROR_PARAMETROS_ENTRADA.getCode())
                                .description(e.toString())
                                .build()))
                        .build())
                .data(ProductList.builder().error(ErrorEnum.Type.ERROR_PARAMETROS_ENTRADA.getMessage()).build())
                .build();
    }

    private PriceList buildObjectDataList(PriceListDTO priceListDTOS) {
        return  mapper.mapBuilder(priceListDTOS, PriceList.PriceListBuilder.class)
                .productOnlineList(buildItems(priceListDTOS.getProductOnlineDTOList()))
                .build();
    }

    private List<ProductResponse> buildItems(List<ProductOnlineDTO> dataDto) {

        return dataDto.stream().map(productOnlineDTO -> ProductResponse.builder()
                        .dependencia(productOnlineDTO.getIdKey().getDependence())
                        .plu(productOnlineDTO.getIdKey().getPlu())
                        .listPrice(productOnlineDTO.getListPrice())
                        .salePrice(productOnlineDTO.getSalePrice())
                        .dateSinco(Date.from(getDate(formatter, productOnlineDTO.getDateSinco()).atZone(ZoneId.systemDefault()).toInstant()))
                        .build())
                .collect(Collectors.toList());
    }

    private LocalDateTime getDate(DateTimeFormatter formatter, String data) {
        return LocalDateTime.parse(data, formatter);
    }

    private Header buildObjectHeader(HeaderDTO headerDto) {
        return Header.builder()
                .transactionId(headerDto.getTransactionId())
                .applicationId(headerDto.getApplicationId())
                .hostname(headerDto.getHostname())
                .user(headerDto.getUser())
                .transactionDate(Date.from(getDate(formatter,headerDto.getTransactionDate()).atZone(ZoneId.systemDefault()).toInstant()))
                .esb(headerDto.getEsb())
                .errors(isNull(headerDto.getErrors())?null:mapear(headerDto.getErrors(), errorDTO -> mapper.mapBuilder(errorDTO, ErrorModel.ErrorModelBuilder.class).build()))
                .build();
    }


}

