package org.springappaston.user.kafka;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springappaston.user.dto.UserDto;
import org.springappaston.user.dto.UserEvent;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class UserEventPublisherTest {
    public static final String TOPIC_NAME = "topic-name";
    private final KafkaTemplate<String, Object> kafkaTemplate = mock();
    private final UserEventPublisher publisher = new UserEventPublisher(kafkaTemplate, TOPIC_NAME);

    @Test
    void shouldPublishUserCreatedEvent() {
        UserDto user = new UserDto(1, "Ana", "ana@example.com", 25);
        publisher.publishEvent(UserEvent.Type.CREATED, user);

        UserEvent expectedEvent = new UserEvent(UserEvent.Type.CREATED, user);
        ArgumentCaptor<UserEvent> captor = ArgumentCaptor.forClass(UserEvent.class);
        verify(kafkaTemplate).send(eq(TOPIC_NAME), captor.capture());
        UserEvent actualEvent = captor.getValue();

        assertEquals(expectedEvent.getType(), actualEvent.getType());
        assertEquals(expectedEvent.getUser(), actualEvent.getUser());
        assertNotEquals(expectedEvent.getTraceId(), actualEvent.getTraceId());

    }
}
