package com.example.dynamiccalc.infrastructure.adapter;

import com.example.dynamiccalc.domain.exception.ExternalServiceUnavailableException;
import com.example.dynamiccalc.infrastructure.cache.PercentageCacheManager;
import com.example.dynamiccalc.infrastructure.external.PercentageClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

class CachedPercentageProviderTest {

    @Mock
    private PercentageCacheManager cacheManager;

    @Mock
    private PercentageClient percentageClient;

    @InjectMocks
    private CachedPercentageProvider provider;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetPercentage_FromCache() {
        when(cacheManager.getPercentage()).thenReturn(Mono.just(10.0));
        when(percentageClient.getPercentage()).thenReturn(Mono.empty());

        StepVerifier.create(provider.getPercentage())
                .expectNextMatches(ps -> ps.getValue() == 10.0 && ps.getSource().equals("CACHE"))
                .verifyComplete();

        verify(cacheManager, times(1)).getPercentage();
    }



    @Test
    void testGetPercentage_FromService() {
        when(cacheManager.getPercentage()).thenReturn(Mono.empty());
        when(percentageClient.getPercentage()).thenReturn(Mono.just(15.0));
        when(cacheManager.savePercentage(15.0)).thenReturn(Mono.empty());

        StepVerifier.create(provider.getPercentage())
                .expectNextMatches(ps -> ps.getValue() == 15.0 && ps.getSource().equals("SERVICE"))
                .verifyComplete();

        verify(cacheManager, times(1)).getPercentage();
        verify(percentageClient, times(1)).getPercentage();
        verify(cacheManager, times(1)).savePercentage(15.0);
    }

    @Test
    void testGetPercentage_FallbackToCache() {
        when(cacheManager.getPercentage())
                .thenReturn(Mono.empty())  // inicial cache vacío
                .thenReturn(Mono.just(12.0)); // fallback
        when(percentageClient.getPercentage()).thenReturn(Mono.error(new RuntimeException("Service down")));

        StepVerifier.create(provider.getPercentage())
                .expectNextMatches(ps -> ps.getValue() == 12.0 && ps.getSource().equals("CACHE-FALLBACK"))
                .verifyComplete();

        verify(cacheManager, times(2)).getPercentage();
        verify(percentageClient, times(1)).getPercentage();
    }

    @Test
    void testGetPercentage_NoValueAvailable() {
        when(cacheManager.getPercentage()).thenReturn(Mono.empty());
        when(percentageClient.getPercentage()).thenReturn(Mono.error(new RuntimeException("Service down")));

        StepVerifier.create(provider.getPercentage())
                .expectErrorSatisfies(error -> {
                    assert error instanceof ExternalServiceUnavailableException;
                    assert error.getMessage().equals("No percentage available");
                })
                .verify();

        verify(cacheManager, times(2)).getPercentage();
        verify(percentageClient, times(1)).getPercentage();
    }
}
