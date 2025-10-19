package org.springappaston.user.service;

import lombok.extern.slf4j.Slf4j;
import org.springappaston.user.dto.UserDto;
import org.springappaston.user.dto.UserEvent;
import org.springappaston.user.entity.User;
import org.springappaston.user.exception.NotFoundException;
import org.springappaston.user.mapper.UserMapper;
import org.springappaston.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Service
public class UserService {
    public static final String NOT_FOUND_MESSAGE = "Пользователь с id %s не найден";
    private final String topicName;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(
            UserRepository userRepository,
            UserMapper userMapper,
            @Value("${spring.application.kafka.user-topic-name}") String topicName,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.topicName = topicName;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public UserDto createUser(UserDto userDto) {
        User user = userMapper.toEntity(userDto);
        if (user.getId() != null) {
            log.warn("Got request to create user with Id {}, but Id will be generated", user.getId());
            user.setId(null);
        }
        user.setCreatedAt(OffsetDateTime.now());
        userRepository.save(user);

        UserDto dto = userMapper.toDto(user);
        publishEvent(UserEvent.Type.CREATED, dto);
        log.info("Got request to create {}, created {}", userDto, dto);
        return dto;
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND_MESSAGE.formatted(id)));
        UserDto dto = userMapper.toDto(user);
        log.info("Retrieved user with id {}, returned {}", user.getId(), dto);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        Iterable<User> allUsers = userRepository.findAll();
        List<UserDto> userList = StreamSupport.stream(allUsers.spliterator(), false)
                .map(userMapper::toDto)
                .collect(Collectors.toList());
        log.info("Retrieved {} users", userList.size());
        return userList;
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
        UserDto dto = userMapper.toDto(user);
        log.info("User with id {} updated by {}, result {}", id, updatedUser, dto);
        return dto;
    }

    @Transactional
    public void deleteUser(int id) {
        UserDto user = getUserById(id);
        userRepository.deleteById(id);
        publishEvent(UserEvent.Type.DELETED, user);
        log.info("Deleted user with id {}", id);
    }

    private void publishEvent(UserEvent.Type type, UserDto user) {
        UserEvent event = new UserEvent(type, user);
        kafkaTemplate.send(topicName, event);
        log.info("Event published: {}", event);
    }
}
