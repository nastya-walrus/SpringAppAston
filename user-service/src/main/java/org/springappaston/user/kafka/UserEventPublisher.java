package org.springappaston.user.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springappaston.user.dto.UserDto;
import org.springappaston.user.dto.UserEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topicName;

    public UserEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${spring.application.kafka.user-topic-name}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    public void publishEvent(UserEvent.Type type, UserDto user) {
        UserEvent event = new UserEvent(type, user);
        kafkaTemplate.send(topicName, event);
        log.info("Event published: {}", event);
    }
}