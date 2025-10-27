package com.example.dynamiccalc.infrastructure.external;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class PercentageClient {
    public Mono<Double> getPercentage() {
        return Mono.just(10.0);
    }
}
