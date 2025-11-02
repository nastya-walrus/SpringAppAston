package org.example.configurationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ErrorResponseDto {

    @Schema(description = "Время отправки сообщения об ошибке")
    private final LocalDateTime timestamp;

    @Schema(description = "Статус ошибки",
            example = "404")
    private final int status;

    @Schema(description = "Краткое описание ошибки",
            example = "Not Found")
    private final String error;

    @Schema(description = "Сообщение об ошибке",
            example = "Пользователь с id 1 не найден")
    private final String message;
}
