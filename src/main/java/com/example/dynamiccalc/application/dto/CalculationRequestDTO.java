package com.example.dynamiccalc.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationRequestDTO {

    @NotNull(message = "num1 no debe ser nulo")
    @DecimalMin(value = "0.0", inclusive = false, message = "num1 debe ser un número positivo")
    private Double num1;

    @NotNull(message = "num2 no debe ser nulo")
    @DecimalMin(value = "0.0", inclusive = false, message = "num2 debe ser un número positivo")
    private Double num2;
}

