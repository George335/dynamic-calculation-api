package com.example.dynamiccalc.application;

import com.example.dynamiccalc.application.dto.CalculationResponseDTO;
import reactor.core.publisher.Mono;

public interface CalculationUseCase {
    Mono<CalculationResponseDTO> calculate(double num1, double num2);
}
