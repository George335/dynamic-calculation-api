package com.example.dynamiccalc.infrastructure.adapter;

import com.example.dynamiccalc.domain.exception.ExternalServiceUnavailableException;
import com.example.dynamiccalc.domain.model.PercentageSource;
import com.example.dynamiccalc.domain.port.PercentageProvider;
import com.example.dynamiccalc.infrastructure.cache.PercentageCacheManager;
import com.example.dynamiccalc.infrastructure.external.PercentageClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class CachedPercentageProvider implements PercentageProvider {

    private final PercentageCacheManager cacheManager;
    private final PercentageClient percentageClient;

    @Override
    public Mono<PercentageSource> getPercentage() {
        return cacheManager.getPercentage()
                .map(p -> {
                    log.info("⚡ Usando valor desde CACHE: {}", p);
                    return new PercentageSource(p, "CACHE");
                })
                .switchIfEmpty(fetchFromExternalService());
    }

    private Mono<PercentageSource> fetchFromExternalService() {
        return percentageClient.getPercentage()
                .flatMap(p -> {
                    log.info("Obtenido desde SERVICE: {}", p);
                    return cacheManager.savePercentage(p)
                            .thenReturn(new PercentageSource(p, "SERVICE"));
                })
                .onErrorResume(error -> {
                    log.warn("Servicio externo falló, intentando usar último valor del caché");
                    return cacheManager.getPercentage()
                            .map(p -> new PercentageSource(p, "CACHE-FALLBACK"))
                            .switchIfEmpty(Mono.error(new ExternalServiceUnavailableException(
                                    "No percentage available")));
                });
    }
}
