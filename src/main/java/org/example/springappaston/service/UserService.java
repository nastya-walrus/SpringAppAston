package org.example.springappaston.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.springappaston.DTO.UserDto;
import org.example.springappaston.entity.User;
import org.example.springappaston.exception.NotFoundException;
import org.example.springappaston.mapper.UserMapper;
import org.example.springappaston.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    public static final String NOT_FOUND_MESSAGE = "Пользователь с id %s не найден";

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserDto createUser(UserDto userDto) {
        User user = userMapper.toEntity(userDto);
        user.setCreatedAt(OffsetDateTime.now());
        userRepository.save(user);
        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND_MESSAGE.formatted(id)));
        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDto updateUser(int id, UserDto updatedUser) {
        Optional<User> optionalUser = userRepository.findById(id);
        User user = optionalUser
                .orElseThrow(() -> new NotFoundException(NOT_FOUND_MESSAGE.formatted(id)));
        user.setName(updatedUser.getName());
        user.setEmail(updatedUser.getEmail());
        user.setAge(updatedUser.getAge());

        userRepository.save(user);
        return userMapper.toDto(user);
    }

    @Transactional
    public void deleteUser(int id) {
        userRepository.deleteById(id);
    }
}
