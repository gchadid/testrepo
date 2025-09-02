package grupoexito.rappiproductdetails.redis;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class RedisConfigurationTest {

    @Mock
    private ReactiveRedisConnectionFactory connectionFactory;

    @InjectMocks
    private RedisConfiguration redisConfiguration;

    @Test
    public void productReactiveRedisTemplate(){
        assertThat(redisConfiguration.productReactiveRedisTemplate(connectionFactory))
                .isInstanceOf(ReactiveRedisTemplate.class);
    }

}