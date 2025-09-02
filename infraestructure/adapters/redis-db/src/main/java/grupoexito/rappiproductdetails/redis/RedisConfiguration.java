package grupoexito.rappiproductdetails.redis;

import grupoexito.rappiproductdetails.domain.producto.response.ProductResponse;
import io.lettuce.core.cluster.ClusterClientOptions;
import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.logging.Level;

@Configuration
@Log
@ConditionalOnProperty(name = "use.redis.caching", havingValue = "true")
public class RedisConfiguration {

    @Value("${spring.rappi.redis.timeout}")
    private long timeout;

    @Value("${spring.rappi.redis.password}")
    private String password;

    @Value("${spring.redis.url}")
    private String redisHost;

    @Value("${spring.redis.port}")
    private Integer redisPort;

    @Bean
    @Primary
    public ReactiveRedisConnectionFactory reactiveRedisConnectionFactory() {
        log.log(Level.INFO, "Initializing redis conexión...");
        RedisStandaloneConfiguration serverConfig = new RedisStandaloneConfiguration(redisHost, redisPort);
        serverConfig.setPassword(password);

        LettuceClientConfiguration clientConfig = LettuceClientConfiguration.builder()
                .commandTimeout(Duration.ofMillis(timeout))
                .clientOptions(ClusterClientOptions.builder()
                        .topologyRefreshOptions(ClusterTopologyRefreshOptions.builder()
                                .enableAllAdaptiveRefreshTriggers()
                                .build())
                        .build())
                .build();

        return new LettuceConnectionFactory(serverConfig, clientConfig);
    }
    @Bean("productsResponseDataTemplate")
    public ReactiveRedisTemplate<String, ProductResponse> productReactiveRedisTemplate(ReactiveRedisConnectionFactory connectionFactory){
        log.log(Level.INFO, "Initializing redis configuration for PriceData...");

        Jackson2JsonRedisSerializer<ProductResponse> serializer = new Jackson2JsonRedisSerializer<>(ProductResponse.class);

        RedisSerializationContext.RedisSerializationContextBuilder<String, ProductResponse> builder =
                RedisSerializationContext.newSerializationContext(new StringRedisSerializer());

        RedisSerializationContext<String, ProductResponse> context = builder.value(serializer).build();

        return new ReactiveRedisTemplate<>(connectionFactory, context);
    }

}
