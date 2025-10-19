package org.springappaston.notificationservice.service;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springappaston.notificationservice.dto.UserDto;
import org.springappaston.notificationservice.dto.UserEvent;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UserNotificationServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private UserNotificationService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new UserNotificationService("from@example.com", mailSender);
    }

    @Test
    void notify_shouldSendMessage() {
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        UserDto dto = new UserDto(1, "Test", "t@example.com", 20);
        UserEvent event = new UserEvent(UserEvent.Type.CREATED, dto, UUID.randomUUID().toString());

        service.notify(event);

        verify(mailSender, times(1)).send(mimeMessage);
    }
}
