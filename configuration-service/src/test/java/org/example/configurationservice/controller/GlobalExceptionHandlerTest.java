package org.example.configurationservice.controller;

import org.example.configurationservice.dto.ErrorResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void testHandleEntityInternalServerError() {
        RuntimeException ex = new RuntimeException("Something went wrong");

        ResponseEntity<ErrorResponseDto> response = handler.handleEntityInternalServerError(ex);

        assertEquals(500, response.getStatusCodeValue());
        ErrorResponseDto body = response.getBody();
        assertNotNull(body);
        assertEquals(500, body.getStatus());
        assertEquals("Internal Server Error", body.getError());
        assertEquals("Something went wrong", body.getMessage());
        assertNotNull(body.getTimestamp());
    }
}
