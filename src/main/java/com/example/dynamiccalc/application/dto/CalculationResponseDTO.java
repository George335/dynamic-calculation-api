package com.example.dynamiccalc.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalculationResponseDTO {
    private double num1;
    private double num2;
    private double percentageApplied;
    private double result;
    private String source;
    private String timestamp;
}


