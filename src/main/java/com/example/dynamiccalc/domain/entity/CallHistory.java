package com.example.dynamiccalc.domain.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("call_history")
public class CallHistory {

    @Id
    private Integer id;

    private String endpoint;

    /**
     * Se almacena en formato JSON (string serializado)
     * para mayor flexibilidad en parámetros dinámicos.
     */
    private String parameters;

    private String response;

    //@Transient
    private String error;

    private LocalDateTime timestamp;

    /**
     * Método de utilidad para crear una entrada exitosa.
     */
    public static CallHistory success(String endpoint, Map<String, Object> params, Object response) {
        return CallHistory.builder()
                .endpoint(endpoint)
                .parameters(params.toString())
                .response(response != null ? response.toString() : null)
                .error(null)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Método de utilidad para crear una entrada con error.
     */
    public static CallHistory failure(String endpoint, Map<String, Object> params, String errorMessage) {
        return CallHistory.builder()
                .endpoint(endpoint)
                .parameters(params.toString())
                .response(null)
                .error(errorMessage)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
