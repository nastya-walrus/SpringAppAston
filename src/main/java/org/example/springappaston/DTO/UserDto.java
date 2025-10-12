package org.example.springappaston.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
public class UserDto {

    private int id;

    @NotNull(message = "Имя обязательно")
    private String name;

    @NotNull
    @Email(message = "Некорректный email")
    private String email;

    @Min(0)
    private int age;

    private OffsetDateTime createdAt;
}
