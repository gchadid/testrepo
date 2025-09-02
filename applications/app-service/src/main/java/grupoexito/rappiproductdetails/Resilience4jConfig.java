package grupoexito.rappiproductdetails;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class Resilience4jConfig {

    @Value("${resilience.ratelimiter.duration}")
    private Integer durationRatelimiter;

    @Value("${resilience.ratelimiter.request}")
    private Integer request;

    @Value("${resilience.ratelimiter.timeout}")
    private Integer timeout;

    RateLimiterConfig rateLimiterConfig(){
        return RateLimiterConfig.custom()
                .limitRefreshPeriod(Duration.ofSeconds(durationRatelimiter))
                .limitForPeriod(request)
                .timeoutDuration(Duration.ofSeconds(timeout))
                .build();
    }

    @Bean
    public RateLimiter rateLimiter(RateLimiterRegistry rateLimiterRegistry) {
        return rateLimiterRegistry().rateLimiter("externalServiceRateLimiter",rateLimiterConfig());
    }

    @Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        RateLimiterRegistry registry = RateLimiterRegistry.ofDefaults();
        registry.rateLimiter("externalServiceRateLimiter",rateLimiterConfig());
        return registry;
    }

}
