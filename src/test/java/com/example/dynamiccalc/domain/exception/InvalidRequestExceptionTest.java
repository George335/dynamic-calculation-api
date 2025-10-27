package com.example.dynamiccalc.domain.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvalidRequestExceptionTest {

    @Test
    void testExceptionMessage() {
        String errorMessage = "Solicitud inválida";
        InvalidRequestException ex = new InvalidRequestException(errorMessage);

        assertEquals(errorMessage, ex.getMessage());
    }

    @Test
    void testExceptionThrown() {
        String errorMessage = "Datos incorrectos";

        InvalidRequestException thrown = assertThrows(
                InvalidRequestException.class,
                () -> { throw new InvalidRequestException(errorMessage); }
        );

        assertEquals(errorMessage, thrown.getMessage());
    }
}
