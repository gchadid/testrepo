package grupoexito.rappiproductdetails.web.reactive.confirmation.mapper;

import grupoexito.rappiproductdetails.domain.producto.Product;
import grupoexito.rappiproductdetails.domain.producto.ProductList;
import grupoexito.rappiproductdetails.web.reactive.confirmation.dto.ProductDTO;
import grupoexito.rappiproductdetails.web.reactive.confirmation.dto.ProductListDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MapperToDomain {

    public ProductList mapInputToDomain(ProductListDTO productListDTO) {
        try {
            return ProductList.builder()
                    .products(buildListaLineaEntrada(productListDTO.getProductDTOList()))
                    .error("")
                    .build();
        } catch (Exception e) {
            return ProductList.builder()
                    .products(List.of())
                    .error("Error en el parseo")
                    .build();
        }
    }

    private List<Product> buildListaLineaEntrada(List<ProductDTO> productDTOList) {
        return productDTOList.stream().map(productDTO -> Product.builder()
                        .plu(productDTO.getPlu())
                        .dependence(productDTO.getDependencia())
                        .build())
                .toList();
    }

}
