package org.springappaston.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springappaston.user.dto.UserDto;
import org.springappaston.user.entity.User;
import org.springappaston.user.exception.NotFoundException;
import org.springappaston.user.mapper.UserMapper;
import org.springappaston.user.repository.UserRepository;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserDto userDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = new User();
        user.setId(1);
        user.setName("Вадим");
        user.setEmail("vadim@mail.ru");
        user.setAge(25);
        user.setCreatedAt(OffsetDateTime.now());

        userDto = new UserDto(1, "Вадим", "vadim@mail.ru", 25);
    }

    @Test
    void createUser_shouldSaveAndReturnDto() {
        when(userMapper.toEntity(any(UserDto.class))).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toDto(any(User.class))).thenReturn(userDto);

        UserDto result = userService.createUser(userDto);

        assertThat(result).isEqualTo(userDto);
        verify(userRepository).save(user);
    }

    @Test
    void getUserById_shouldReturnDto_whenUserExists() {
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(userDto);

        UserDto result = userService.getUserById(1);

        assertThat(result).isEqualTo(userDto);
    }

    @Test
    void getUserById_shouldThrowException_whenUserNotFound() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.getUserById(99));
    }

    @Test
    void getAllUsers_shouldReturnListOfDtos() {
        List<User> users = List.of(user);
        List<UserDto> dtos = List.of(userDto);

        when(userRepository.findAll()).thenReturn(users);
        when(userMapper.toDto(user)).thenReturn(userDto);

        List<UserDto> result = userService.getAllUsers();

        assertThat(result).hasSize(1).containsExactly(userDto);
    }

    @Test
    void updateUser_shouldUpdateAndReturnDto_whenUserExists() {
        UserDto updatedDto = new UserDto(1, "Алина", "alina@mail.ru", 30);

        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(updatedDto);

        UserDto result = userService.updateUser(1, updatedDto);

        assertThat(result.getName()).isEqualTo("Алина");
        assertThat(result.getEmail()).isEqualTo("alina@mail.ru");
        assertThat(result.getAge()).isEqualTo(30);
    }

    @Test
    void updateUser_shouldThrowException_whenUserNotFound() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.updateUser(99, userDto));
    }

    @Test
    void deleteUser_shouldCallRepositoryDeleteById() {
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        userService.deleteUser(1);
    }
}