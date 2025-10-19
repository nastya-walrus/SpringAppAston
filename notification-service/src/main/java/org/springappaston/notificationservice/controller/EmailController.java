package org.springappaston.notificationservice.controller;

import lombok.RequiredArgsConstructor;
import org.springappaston.notificationservice.dto.UserEvent;
import org.springappaston.notificationservice.service.UserNotificationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EmailController {
    private final UserNotificationService service;

    @PostMapping("sendMessage")
    public void send(@RequestBody UserEvent userEvent) {
        service.notify(userEvent);
    }

}
