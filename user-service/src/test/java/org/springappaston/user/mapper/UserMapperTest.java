package org.springappaston.user.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springappaston.user.dto.UserDto;
import org.springappaston.user.entity.User;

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
    }

    @Test
    void toEntity_shouldMapDtoToEntityCorrectly() {
        UserDto dto = new UserDto(
                2,
                "Кирилл",
                "kirill@mail.ru",
                30
        );

        User user = userMapper.toEntity(dto);

        assertThat(user.getId()).isEqualTo(dto.getId());
        assertThat(user.getName()).isEqualTo(dto.getName());
        assertThat(user.getEmail()).isEqualTo(dto.getEmail());
        assertThat(user.getAge()).isEqualTo(dto.getAge());
    }
}
