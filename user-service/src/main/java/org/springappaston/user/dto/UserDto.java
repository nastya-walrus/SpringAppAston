package org.springappaston.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Сущность пользователя")
public class UserDto {

    @Schema(description = "Уникальный идентификатор пользователя",
            example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Integer id;

    @NotBlank(message = "Имя обязательно")
    @Schema(description = "ФИО", example = "Иванов Иван Иванович")
    private String name;

    @NotNull
    @Email(message = "Некорректный email")
    @Schema(description = "Почта", example = "ivanov@mail.ru")
    private String email;

    @Min(0)
    @Schema(description = "Возраст", example = "25")
    private int age;
}
