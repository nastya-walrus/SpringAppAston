package org.springappaston.notificationservice.kafka;

import lombok.RequiredArgsConstructor;
import org.springappaston.notificationservice.dto.UserEvent;
import org.springappaston.notificationservice.service.UserNotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEventListener {
    private final UserNotificationService service;

    @KafkaListener(topics = "${spring.application.kafka.user-topic-name}", groupId = "aston")
    public void listen(UserEvent event) {
        service.notify(event);
    }
}
