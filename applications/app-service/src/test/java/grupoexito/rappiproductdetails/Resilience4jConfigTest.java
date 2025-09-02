package grupoexito.rappiproductdetails;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

@RunWith(MockitoJUnitRunner.class)
public class Resilience4jConfigTest {


    @InjectMocks
    private Resilience4jConfig config;



    @Before
    public void setUp() {
        ReflectionTestUtils.setField(config, "durationRatelimiter", 10);

    }

    // The durationRatelimiter value is null, which should throw a NullPointerException.
    @Test(expected = NullPointerException.class)
    public void test_duration_ratelimiter_null() {
        Resilience4jConfig config = new Resilience4jConfig();
        config.rateLimiterConfig();
    }

    // The request value is null, which should throw a NullPointerException.
    @Test(expected = NullPointerException.class)
    public void test_request_null() {
        Resilience4jConfig config = new Resilience4jConfig();
        config.rateLimiterConfig();
    }

    // The timeout value is null, which should throw a NullPointerException.
    @Test(expected = NullPointerException.class)
    public void test_timeout_null() {
        Resilience4jConfig config = new Resilience4jConfig();
        config.rateLimiterConfig();
    }

}