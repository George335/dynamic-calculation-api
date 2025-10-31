package com.example.dynamiccalc.infrastructure.handler;

import com.example.dynamiccalc.domain.exception.ExternalServiceUnavailableException;
import com.example.dynamiccalc.application.impl.CallHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final CallHistoryService callHistoryService;

    @ExceptionHandler(ExternalServiceUnavailableException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleExternalServiceUnavailable(
            ExternalServiceUnavailableException ex, ServerWebExchange exchange) {

        Map<String, Object> body = buildBody(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Servicio externo no disponible",
                ex.getMessage(),
                exchange
        );

        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body));
    }

    @ExceptionHandler(org.springframework.web.server.ServerWebInputException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleServerWebInputException(
            org.springframework.web.server.ServerWebInputException ex, ServerWebExchange exchange) {

        Map<String, Object> params = new HashMap<>();
        params.put("body", "JSON inválido");

        return callHistoryService.logFailure("/api/calculate", params, ex.getMessage())
                .then(Mono.defer(() -> {
                    Map<String, Object> body = buildBody(
                            HttpStatus.BAD_REQUEST,
                            "Error en el formato del cuerpo JSON",
                            "Verifica que num1 y num2 sean valores numéricos válidos",
                            exchange
                    );

                    return Mono.just(
                            ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .body(body)
                    );
                }));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleValidationErrors(
            WebExchangeBindException ex, ServerWebExchange exchange) {

        Map<String, Object> errors = new LinkedHashMap<>();
        ex.getFieldErrors().forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));

        Map<String, Object> params = new HashMap<>();
        params.put("body", errors);

        return callHistoryService.logFailure(exchange.getRequest().getPath().value(), params, "Error de validación @Valid")
                .then(Mono.defer(() -> {
                    Map<String, Object> body = new LinkedHashMap<>();
                    body.put("timestamp", LocalDateTime.now().toString());
                    body.put("status", HttpStatus.BAD_REQUEST.value());
                    body.put("error", "Error de validación");
                    body.put("messages", errors);
                    body.put("path", exchange.getRequest().getPath().value());

                    return Mono.just(
                            ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .body(body)
                    );
                }));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleGenericException(
            Exception ex, ServerWebExchange exchange) {

        Map<String, Object> body = buildBody(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                ex.getMessage(),
                exchange
        );

        return Mono.just(ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body));
    }

    private Map<String, Object> buildBody(HttpStatus status, String error, String message, ServerWebExchange exchange) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        body.put("path", exchange.getRequest().getPath().value());
        return body;
    }
}
