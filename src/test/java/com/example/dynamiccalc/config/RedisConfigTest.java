package com.example.dynamiccalc.config;

import com.example.dynamiccalc.infrastructure.config.RedisConfig;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class RedisConfigTest {

    @Test
    void testReactiveRedisTemplateBeanCreation() {
        ReactiveRedisConnectionFactory factory = mock(ReactiveRedisConnectionFactory.class);

        RedisConfig config = new RedisConfig();
        ReactiveRedisTemplate<String, Double> template = config.reactiveRedisTemplate(factory);

        assertNotNull(template);
    }
}
