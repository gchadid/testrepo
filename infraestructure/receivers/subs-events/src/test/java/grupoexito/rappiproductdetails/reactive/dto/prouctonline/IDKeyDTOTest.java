package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class IDKeyDTOTest {


    // Creating an instance of IDKeyDTO with valid plu and dependence values should succeed
    @Test
    public void test_createInstanceWithValidValues() {
        IDKeyDTO dto = IDKeyDTO.builder()
                .plu(123)
                .dependence("abc")
                .build();

        assertEquals(Integer.valueOf(123), dto.getPlu());
        assertEquals("abc", dto.getDependence());
    }

    // Getting the plu and dependence values from an instance of IDKeyDTO should return the same values that were set
    @Test
    public void test_getPluAndDependenceValues() {
        IDKeyDTO dto = IDKeyDTO.builder()
                .plu(123)
                .dependence("abc")
                .build();

        assertEquals(Integer.valueOf(123), dto.getPlu());
        assertEquals("abc", dto.getDependence());
    }

    // Setting the plu and dependence values of an instance of IDKeyDTO to new valid values should succeed
    @Test
    public void test_setPluAndDependenceValues() {
        IDKeyDTO dto = IDKeyDTO.builder()
                .plu(123)
                .dependence("abc")
                .build();

        dto.setPlu(456);
        dto.setDependence("def");

        assertEquals(Integer.valueOf(456), dto.getPlu());
        assertEquals("def", dto.getDependence());
    }

}