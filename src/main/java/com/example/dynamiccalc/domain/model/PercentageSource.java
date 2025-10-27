package com.example.dynamiccalc.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PercentageSource {
    private final double value;
    private final String source;
}
