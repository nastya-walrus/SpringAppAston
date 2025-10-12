package org.example.springappaston.mapper;

import org.example.springappaston.DTO.UserDto;
import org.example.springappaston.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Test
    void toDto_shouldMapEntityToDtoCorrectly() {
        User user = new User();
        user.setId(1);
        user.setName("Дима");
        user.setEmail("dima@mail.ru");
        user.setAge(25);
        user.setCreatedAt(OffsetDateTime.now());

        UserDto dto = userMapper.toDto(user);

        assertThat(dto.getId()).isEqualTo(user.getId());
        assertThat(dto.getName()).isEqualTo(user.getName());
        assertThat(dto.getEmail()).isEqualTo(user.getEmail());
        assertThat(dto.getAge()).isEqualTo(user.getAge());
        assertThat(dto.getCreatedAt()).isEqualTo(user.getCreatedAt());
    }

    @Test
    void toEntity_shouldMapDtoToEntityCorrectly() {
        UserDto dto = new UserDto(
                2,
                "Кирилл",
                "kirill@mail.ru",
                30,
                OffsetDateTime.now()
        );

        User user = userMapper.toEntity(dto);

        assertThat(user.getId()).isEqualTo(dto.getId());
        assertThat(user.getName()).isEqualTo(dto.getName());
        assertThat(user.getEmail()).isEqualTo(dto.getEmail());
        assertThat(user.getAge()).isEqualTo(dto.getAge());
        assertThat(user.getCreatedAt()).isEqualTo(dto.getCreatedAt());
    }
}
