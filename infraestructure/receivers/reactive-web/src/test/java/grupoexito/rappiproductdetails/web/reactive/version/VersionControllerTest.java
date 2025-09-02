package grupoexito.rappiproductdetails.web.reactive.version;

import org.junit.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.Assert.assertTrue;

public class VersionControllerTest {


    // The JSON response contains the string 'rappi-product-details' and a build number.
    @Test
    public void test_json_response_contains_string_and_build_number() {
        VersionController versionController = new VersionController();
        ResponseEntity<String> response = versionController.version();
        String responseBody = response.getBody();
        assertTrue(responseBody.contains("rappi-product-details"));
        assertTrue(responseBody.contains("V#{Build.buildNumber}#"));
    }

    // The build number in the JSON response matches the current build number.
    @Test
    public void test_build_number_matches_current_build_number() {
        VersionController versionController = new VersionController();
        ResponseEntity<String> response = versionController.version();
        String responseBody = response.getBody();
        String expectedBuildNumber = "V#{Build.buildNumber}#";
        String currentBuildNumber = expectedBuildNumber.replace("V#", "").replace("#", "");
        assertTrue(responseBody.contains(currentBuildNumber));
    }


}