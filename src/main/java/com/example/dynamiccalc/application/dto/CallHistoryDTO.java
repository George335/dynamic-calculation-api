package com.example.dynamiccalc.application.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallHistoryDTO {

    private Integer id;
    private String endpoint;
    private String parameters;
    private String response;
    private String error;
    private LocalDateTime timestamp;
}
