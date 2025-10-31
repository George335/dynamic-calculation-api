package com.example.dynamiccalc.infrastructure.handler;

import com.example.dynamiccalc.domain.exception.ExternalServiceUnavailableException;
import com.example.dynamiccalc.application.impl.CallHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
        import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.RequestPath;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.validation.FieldError;


class GlobalExceptionHandlerTest {

    @Mock
    private CallHistoryService callHistoryService;

    @Mock
    private ServerWebExchange exchange;

    @Mock
    private ServerHttpRequest request;

    private GlobalExceptionHandler handler;

    @Mock
    private RequestPath requestPath;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        handler = new GlobalExceptionHandler(callHistoryService);

        when(exchange.getRequest()).thenReturn(request);
        when(request.getPath()).thenReturn(requestPath);
        when(requestPath.value()).thenReturn("/api/calculate");
    }

    @Test
    void testHandleExternalServiceUnavailable() {
        ExternalServiceUnavailableException ex = new ExternalServiceUnavailableException("Servicio caído");

        Mono<ResponseEntity<Map<String, Object>>> result = handler.handleExternalServiceUnavailable(ex, exchange);

        StepVerifier.create(result)
                .expectNextMatches(resp -> resp.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE &&
                        resp.getBody().get("message").equals("Servicio caído"))
                .verifyComplete();
    }

    @Test
    void testHandleServerWebInputException() {
        ServerWebInputException ex = new ServerWebInputException("JSON inválido");

        when(callHistoryService.logFailure(anyString(), anyMap(), anyString())).thenReturn(Mono.empty());

        Mono<ResponseEntity<Map<String, Object>>> result = handler.handleServerWebInputException(ex, exchange);

        StepVerifier.create(result)
                .assertNext(resp -> {
                    assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
                    assertNotNull(resp.getBody());
                    assertEquals("Error en el formato del cuerpo JSON", resp.getBody().get("error"));
                    assertEquals("/api/calculate", resp.getBody().get("path"));
                    assertTrue(resp.getBody().get("message").toString().contains("num1"));
                })
                .verifyComplete();

        ArgumentCaptor<Map<String, Object>> mapCaptor = ArgumentCaptor.forClass(Map.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        verify(callHistoryService, times(1))
                .logFailure(eq("/api/calculate"), mapCaptor.capture(), messageCaptor.capture());

        Map<String, Object> loggedMap = mapCaptor.getValue();
        assertTrue(loggedMap.containsKey("body"));
        assertEquals("JSON inválido", loggedMap.get("body"));

        assertTrue(messageCaptor.getValue().contains("JSON inválido"));
    }

    @Test
    void testHandleGenericException() {
        Exception ex = new Exception("Error inesperado");

        Mono<ResponseEntity<Map<String, Object>>> result = handler.handleGenericException(ex, exchange);

        StepVerifier.create(result)
                .expectNextMatches(resp -> resp.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR &&
                        resp.getBody().get("message").equals("Error inesperado"))
                .verifyComplete();
    }

    @Test
    void testHandleValidationErrors() {
        WebExchangeBindException ex = mock(WebExchangeBindException.class);
        FieldError fieldError = new FieldError("calculationRequestDTO", "num1", "must not be null");
        when(ex.getFieldErrors()).thenReturn(List.of(fieldError));

        when(callHistoryService.logFailure(anyString(), anyMap(), anyString())).thenReturn(Mono.empty());

        Mono<ResponseEntity<Map<String, Object>>> result = handler.handleValidationErrors(ex, exchange);

        StepVerifier.create(result)
                .assertNext(resp -> {
                    assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
                    Map<String, Object> body = resp.getBody();
                    assertNotNull(body);
                    assertEquals("Error de validación", body.get("error"));
                    assertEquals("/api/calculate", body.get("path"));
                    assertTrue(((Map<?, ?>) body.get("messages")).containsKey("num1"));
                    assertEquals("must not be null", ((Map<?, ?>) body.get("messages")).get("num1"));
                })
                .verifyComplete();

        verify(callHistoryService, times(1))
                .logFailure(eq("/api/calculate"), anyMap(), eq("Error de validación @Valid"));
    }
}
