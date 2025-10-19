package org.springappaston.notificationservice.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springappaston.notificationservice.dto.UserDto;
import org.springappaston.notificationservice.dto.UserEvent;
import org.springappaston.notificationservice.service.UserNotificationService;

import java.util.UUID;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class EmailControllerTest {

    @Mock
    private UserNotificationService service;

    private EmailController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new EmailController(service);
    }

    @Test
    void send_shouldDelegateToService() {
        UserDto dto = new UserDto(1, "Name", "mail@example.com", 25);
        UserEvent event = new UserEvent(UserEvent.Type.CREATED, dto, UUID.randomUUID().toString());

        controller.send(event);

        verify(service, times(1)).notify(event);
    }
}
