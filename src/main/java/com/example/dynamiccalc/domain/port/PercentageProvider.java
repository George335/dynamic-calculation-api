package com.example.dynamiccalc.domain.port;

import com.example.dynamiccalc.domain.model.PercentageSource;
import reactor.core.publisher.Mono;

public interface PercentageProvider {
    Mono<PercentageSource> getPercentage();
}
