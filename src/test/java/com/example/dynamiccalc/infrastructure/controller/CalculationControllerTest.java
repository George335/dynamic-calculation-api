package com.example.dynamiccalc.infrastructure.controller;

import com.example.dynamiccalc.application.CalculationUseCase;
import com.example.dynamiccalc.application.HistoryUseCase;
import com.example.dynamiccalc.application.dto.CalculationRequestDTO;
import com.example.dynamiccalc.application.dto.CalculationResponseDTO;
import com.example.dynamiccalc.application.dto.CallHistoryDTO;
import com.example.dynamiccalc.domain.entity.CallHistory;
import com.example.dynamiccalc.application.mapper.CallHistoryMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

class CalculationControllerTest {

    private CalculationController controller;
    private HistoryUseCase historyUseCase;
    private CalculationUseCase calculationUseCase;
    private CallHistoryMapper callHistoryMapper;

    @BeforeEach
    void setUp() {
        historyUseCase = Mockito.mock(HistoryUseCase.class);
        calculationUseCase = Mockito.mock(CalculationUseCase.class);
        callHistoryMapper = Mockito.mock(CallHistoryMapper.class);
        controller = new CalculationController(historyUseCase, calculationUseCase, callHistoryMapper);
    }

    @Test
    void testCalculate() {
        CalculationRequestDTO request = new CalculationRequestDTO();
        request.setNum1(10.0);
        request.setNum2(20.0);

        CalculationResponseDTO responseDTO = new CalculationResponseDTO(10.0, 20.0, 5.0, 31.5, "SERVICE", LocalDateTime.now().toString());

        when(calculationUseCase.calculate(10.0, 20.0)).thenReturn(Mono.just(responseDTO));

        StepVerifier.create(controller.calculate(request))
                .expectNextMatches(resp -> resp.getBody().equals(responseDTO))
                .verifyComplete();
    }

    @Test
    void testGetHistory() {
        CallHistory ch1 = new CallHistory(1, "/api/calc", "{num1=10}", "result", null, LocalDateTime.now());
        CallHistory ch2 = new CallHistory(2, "/api/calc", "{num1=20}", "result2", null, LocalDateTime.now());

        when(historyUseCase.getHistory(anyInt(), anyInt()))
                .thenReturn(Flux.just(ch1, ch2));

        // Mockea el mapper
        when(callHistoryMapper.toDTO(ch1)).thenReturn(
                new CallHistoryDTO(1, "/api/calc", "{num1=10}", "result", null, ch1.getTimestamp())
        );
        when(callHistoryMapper.toDTO(ch2)).thenReturn(
                new CallHistoryDTO(2, "/api/calc", "{num1=20}", "result2", null, ch2.getTimestamp())
        );

        StepVerifier.create(controller.getHistory(0, 10))
                .expectNextCount(2)
                .verifyComplete();
    }

}
