package org.springappaston.notificationservice.kafka;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springappaston.notificationservice.dto.UserEvent;
import org.springappaston.notificationservice.service.UserNotificationService;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class UserEventListenerTest {

    @Mock
    private UserNotificationService service;

    private UserEventListener listener;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        listener = new UserEventListener(service);
    }

    @Test
    void listen_shouldCallService() {
        UserEvent event = new UserEvent(UserEvent.Type.CREATED, null, null);
        listener.listen(event);

        verify(service, times(1)).notify(event);
    }
}
