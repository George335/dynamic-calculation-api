package com.example.dynamiccalc.domain.service;

import com.example.dynamiccalc.application.impl.CallHistoryService;
import com.example.dynamiccalc.domain.entity.CallHistory;
import com.example.dynamiccalc.domain.port.CallHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.Mockito.*;

class CallHistoryServiceTest {

    @Mock
    private CallHistoryRepository repository;

    @InjectMocks
    private CallHistoryService service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLogSuccess() {
        CallHistory saved = CallHistory.success("/api/test", Map.of("param", 1), "response");
        when(repository.save(any(CallHistory.class))).thenReturn(Mono.just(saved));

        StepVerifier.create(service.logSuccess("/api/test", Map.of("param", 1), "response"))
                .verifyComplete();

        verify(repository, times(1)).save(any(CallHistory.class));
    }

    @Test
    void testLogFailure() {
        CallHistory saved = CallHistory.failure("/api/test", Map.of("param", 1), "error");
        when(repository.save(any(CallHistory.class))).thenReturn(Mono.just(saved));

        StepVerifier.create(service.logFailure("/api/test", Map.of("param", 1), "error"))
                .verifyComplete();

        verify(repository, times(1)).save(any(CallHistory.class));
    }

    @Test
    void testGetRecentHistory_Pagination() {
        LocalDateTime now = LocalDateTime.now();

        CallHistory h1 = new CallHistory(1, "/api/1", "{}", "resp1", null, now.minusMinutes(5));
        CallHistory h2 = new CallHistory(2, "/api/2", "{}", "resp2", null, now.minusMinutes(3));
        CallHistory h3 = new CallHistory(3, "/api/3", "{}", "resp3", null, now.minusMinutes(1));

        when(repository.findAll()).thenReturn(Flux.just(h1, h2, h3));

        StepVerifier.create(service.getRecentHistory(0, 2))
                .expectNext(h3, h2)
                .verifyComplete();

        StepVerifier.create(service.getRecentHistory(1, 2))
                .expectNext(h1)
                .verifyComplete();
    }
}
