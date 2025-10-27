package com.example.dynamiccalc.infrastructure.external;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class PercentageClientTest {

    private final PercentageClient client = new PercentageClient();

    @Test
    void testGetPercentage_ReturnsValue() {
        Mono<Double> result = client.getPercentage();

        StepVerifier.create(result)
                .expectNext(10.0)
                .verifyComplete();
    }

    @Test
    void testGetPercentage_IsNotEmpty() {
        Mono<Double> result = client.getPercentage();

        StepVerifier.create(result)
                .assertNext(value -> {
                    assert value != null;
                    assert value == 10.0;
                })
                .verifyComplete();
    }
}

