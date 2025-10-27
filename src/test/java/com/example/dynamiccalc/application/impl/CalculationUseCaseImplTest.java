package com.example.dynamiccalc.application.impl;

import com.example.dynamiccalc.domain.model.PercentageSource;
import com.example.dynamiccalc.domain.port.PercentageProvider;
import com.example.dynamiccalc.domain.service.CallHistoryService;
import com.example.dynamiccalc.application.dto.CalculationResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CalculationUseCaseImplTest {

    @Mock
    private PercentageProvider percentageProvider;

    @Mock
    private CallHistoryService callHistoryService;

    @InjectMocks
    private CalculationUseCaseImpl calculationUseCase;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCalculate_Success() {
        double num1 = 10.0;
        double num2 = 20.0;
        PercentageSource ps = new PercentageSource(5.0, "SERVICE");

        // Mockeamos porcentaje
        when(percentageProvider.getPercentage()).thenReturn(Mono.just(ps));
        // Mockeamos logSuccess
        when(callHistoryService.logSuccess(any(), any(), any())).thenReturn(Mono.empty());

        Mono<CalculationResponseDTO> result = calculationUseCase.calculate(num1, num2);

        StepVerifier.create(result)
                .assertNext(resp -> {
                    double expectedSum = num1 + num2;
                    double expectedResult = expectedSum + (expectedSum * ps.getValue() / 100);

                    assert resp.getNum1() == num1;
                    assert resp.getNum2() == num2;
                    assert resp.getPercentageApplied() == ps.getValue();
                    assert resp.getResult() == expectedResult;
                    assert resp.getSource().equals("SERVICE");
                    assert resp.getTimestamp() != null;
                })
                .verifyComplete();

        verify(callHistoryService, times(1)).logSuccess(any(), any(), any());
    }

    @Test
    void testCalculate_Failure() {
        double num1 = 10.0;
        double num2 = 20.0;
        RuntimeException exception = new RuntimeException("Percentage service failed");

        when(percentageProvider.getPercentage()).thenReturn(Mono.error(exception));
        when(callHistoryService.logFailure(any(), any(), anyString())).thenReturn(Mono.empty());

        Mono<CalculationResponseDTO> result = calculationUseCase.calculate(num1, num2);

        StepVerifier.create(result)
                .expectErrorMatches(err -> err instanceof RuntimeException &&
                        err.getMessage().equals("Percentage service failed"))
                .verify();

        verify(callHistoryService, times(1)).logFailure(any(), any(), anyString());
    }
}
