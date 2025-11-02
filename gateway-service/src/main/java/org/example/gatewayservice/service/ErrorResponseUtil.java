package org.example.gatewayservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;

public class ErrorResponseUtil {

    private ErrorResponseUtil() {
        // Запрет создания экземпляров, т.к. это утилитный класс
    }

    public static ResponseEntity<byte[]> createErrorResponse(
            HttpStatus status, String error, String message, String path) {

        String errorMessage = String.format(
                """
                        {
                            "status": "%s",
                            "error": "%s",
                            "message": "%s",
                            "path": "%s"}
                    """.stripIndent(),
                status.value(), error, message, path
        );

        return ResponseEntity
                .status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorMessage.getBytes(StandardCharsets.UTF_8));
    }
}
