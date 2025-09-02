package grupoexito.rappiproductdetails.reactive.dto.prouctonline;

import org.junit.Test;

import static org.junit.Assert.*;

public class ErrorModelDTOTest {


    // Creating an instance of ErrorModelDTO with valid parameters should set the code, type and description attributes correctly.
    @Test
    public void test_valid_parameters() {
        ErrorModelDTO errorModelDTO = ErrorModelDTO.builder()
                .code("123")
                .type("error")
                .description("Invalid input")
                .build();

        assertEquals("123", errorModelDTO.getCode());
        assertEquals("error", errorModelDTO.getType());
        assertEquals("Invalid input", errorModelDTO.getDescription());
    }

    // The toString() method should return a string representation of the object with the code, type and description attributes.
    @Test
    public void test_toString() {
        ErrorModelDTO errorModelDTO = ErrorModelDTO.builder()
                .code("123")
                .type("error")
                .description("Invalid input")
                .build();

        String expected = "ErrorModelDTO(code=123, type=error, description=Invalid input)";
        assertEquals(expected, errorModelDTO.toString());
    }

    // The equals() method should return true when comparing two ErrorModelDTO objects with the same code, type and description attributes.
    @Test
    public void test_equals() {
        ErrorModelDTO errorModelDTO1 = ErrorModelDTO.builder()
                .code("123")
                .type("error")
                .description("Invalid input")
                .build();

        ErrorModelDTO errorModelDTO2 = ErrorModelDTO.builder()
                .code("123")
                .type("error")
                .description("Invalid input")
                .build();

        assertTrue(errorModelDTO1.equals(errorModelDTO2));
    }


    // Creating an instance of ErrorModelDTO with empty code, type or description parameters should not throw an exception.
    @Test
    public void test_empty_parameters() {
        ErrorModelDTO errorModelDTO = ErrorModelDTO.builder()
                .code("")
                .type("")
                .description("")
                .build();

        assertNotNull(errorModelDTO);
    }


}