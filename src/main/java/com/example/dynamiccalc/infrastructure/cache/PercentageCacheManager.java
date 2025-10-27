package com.example.dynamiccalc.infrastructure.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class PercentageCacheManager {

    private static final String CACHE_KEY = "percentage";

    private final ReactiveRedisTemplate<String, Double> redisTemplate;

    @Value("${cache.percentage.ttl:30}")
    private long ttlMinutes;

    @Value("${cache.percentage.ttl:30}")
    private long ttlSeconds;

    public Mono<Double> getPercentage() {
        return redisTemplate.opsForValue().get(CACHE_KEY);
    }

    public Mono<Boolean> savePercentage(Double value) {
        return redisTemplate.opsForValue()
                .set(CACHE_KEY, value, Duration.ofMinutes(ttlMinutes));
                //.set(CACHE_KEY, value, Duration.ofSeconds(ttlSeconds));
    }
}
