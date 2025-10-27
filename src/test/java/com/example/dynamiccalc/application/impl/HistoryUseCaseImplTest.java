package com.example.dynamiccalc.application.impl;

import com.example.dynamiccalc.domain.entity.CallHistory;
import com.example.dynamiccalc.domain.service.CallHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.Mockito.*;

class HistoryUseCaseImplTest {

    @Mock
    private CallHistoryService callHistoryService;

    @InjectMocks
    private HistoryUseCaseImpl historyUseCase;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetHistory() {
        CallHistory ch1 = CallHistory.builder()
                .id(1)
                .endpoint("/api/calc")
                .parameters("{num1=10,num2=20}")
                .response("result1")
                .timestamp(LocalDateTime.now())
                .build();

        CallHistory ch2 = CallHistory.builder()
                .id(2)
                .endpoint("/api/calc")
                .parameters("{num1=30,num2=40}")
                .response("result2")
                .timestamp(LocalDateTime.now())
                .build();

        when(callHistoryService.getRecentHistory(0, 10))
                .thenReturn(Flux.fromIterable(Arrays.asList(ch1, ch2)));

        Flux<CallHistory> result = historyUseCase.getHistory(0, 10);

        StepVerifier.create(result)
                .expectNext(ch1)
                .expectNext(ch2)
                .verifyComplete();

        verify(callHistoryService, times(1)).getRecentHistory(0, 10);
    }

    @Test
    void testGetHistory_Empty() {
        when(callHistoryService.getRecentHistory(0, 10))
                .thenReturn(Flux.empty());

        Flux<CallHistory> result = historyUseCase.getHistory(0, 10);

        StepVerifier.create(result)
                .verifyComplete();

        verify(callHistoryService, times(1)).getRecentHistory(0, 10);
    }
}
