package com.example.dynamiccalc.infrastructure.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.mockito.Mockito.*;

class PercentageCacheManagerTest {

    @Mock
    private ReactiveRedisTemplate<String, Double> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, Double> valueOps;

    @InjectMocks
    private PercentageCacheManager cacheManager;

    @BeforeEach
    void setup() throws Exception {
        MockitoAnnotations.openMocks(this);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);

        java.lang.reflect.Field field = PercentageCacheManager.class.getDeclaredField("ttlSeconds");
        field.setAccessible(true);
        field.set(cacheManager, 30L);
    }



    @Test
    void testGetPercentage_ReturnsValue() {
        when(valueOps.get("percentage")).thenReturn(Mono.just(10.0));

        StepVerifier.create(cacheManager.getPercentage())
                .expectNext(10.0)
                .verifyComplete();

        verify(valueOps, times(1)).get("percentage");
    }

    @Test
    void testGetPercentage_Empty() {
        when(valueOps.get("percentage")).thenReturn(Mono.empty());

        StepVerifier.create(cacheManager.getPercentage())
                .verifyComplete();

        verify(valueOps, times(1)).get("percentage");
    }

    @Test
    void testSavePercentage_Success() {
        when(valueOps.set(eq("percentage"), eq(15.0), any(Duration.class)))
                .thenReturn(Mono.just(true));

        StepVerifier.create(cacheManager.savePercentage(15.0))
                .expectNext(true)
                .verifyComplete();

        verify(valueOps, times(1)).set(eq("percentage"), eq(15.0), any(Duration.class));
    }

    @Test
    void testSavePercentage_Failure() {
        when(valueOps.set(eq("percentage"), eq(20.0), any(Duration.class)))
                .thenReturn(Mono.just(false));

        StepVerifier.create(cacheManager.savePercentage(20.0))
                .expectNext(false)
                .verifyComplete();

        verify(valueOps, times(1)).set(eq("percentage"), eq(20.0), any(Duration.class));
    }
}
