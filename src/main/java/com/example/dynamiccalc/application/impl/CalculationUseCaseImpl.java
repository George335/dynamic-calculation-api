package com.example.dynamiccalc.application.impl;

import com.example.dynamiccalc.application.CalculationUseCase;
import com.example.dynamiccalc.application.dto.CalculationResponseDTO;
import com.example.dynamiccalc.domain.model.PercentageSource;
import com.example.dynamiccalc.domain.port.PercentageProvider;
import com.example.dynamiccalc.domain.service.CallHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Caso de uso principal para:
 *  - Guardar el historial de llamadas (de manera asíncrona)
 *  - Consultar el historial con paginación
 */
@Service
@RequiredArgsConstructor
public class CalculationUseCaseImpl implements CalculationUseCase {

    private final PercentageProvider percentageProvider;
    private final CallHistoryService callHistoryService;


    @Override
    public Mono<CalculationResponseDTO> calculate(double num1, double num2) {
        Map<String, Object> params = new HashMap<>();
        params.put("num1", num1);
        params.put("num2", num2);

        return percentageProvider.getPercentage()
                .map(ps -> buildResponse(num1, num2, ps))
                .flatMap(response ->
                        callHistoryService.logSuccess("/api/calculate", params, response)
                                .thenReturn(response)
                )
                .onErrorResume(error -> {
                    callHistoryService.logFailure("/api/calculate", params, error.getMessage());
                    return Mono.error(error);
                });
    }

    private CalculationResponseDTO buildResponse(double num1, double num2, PercentageSource ps) {
        double sum = num1 + num2;
        double result = sum + (sum * ps.getValue() / 100);

        return CalculationResponseDTO.builder()
                .num1(num1)
                .num2(num2)
                .percentageApplied(ps.getValue())
                .result(result)
                .source(ps.getSource())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }
}
