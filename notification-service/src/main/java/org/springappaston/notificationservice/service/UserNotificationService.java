package org.springappaston.notificationservice.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springappaston.notificationservice.dto.UserEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserNotificationService {
    private final static String MESSAGE_ON_CREATE = "Здравствуйте! Ваш аккаунт успешно создан";
    private final static String MESSAGE_ON_DELETE = "Здравствуйте! Ваш аккаунт был удалён";
    private final static String SUBJECT = "Информационное письмо от сервиса";
    private final String senderEmail;
    private final JavaMailSender mailSender;

    public UserNotificationService(@Value("no_reply@aston.ru") String senderEmail, JavaMailSender mailSender) {
        this.senderEmail = senderEmail;
        this.mailSender = mailSender;
    }

    public void notify(UserEvent userEvent) {
        try {
            String email = userEvent.getUser().getEmail();
            String text = switch (userEvent.getType()) {
                case CREATED -> MESSAGE_ON_CREATE;
                case DELETED -> MESSAGE_ON_DELETE;
            };
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(email);
            helper.setSubject(SUBJECT);
            helper.setText(text);
            helper.setFrom(senderEmail);
            mailSender.send(message);
            log.info("Letter sent on email \"{}\" with text \"{}\"", email, text);
            log.debug("Sent {}", message);
        } catch (MessagingException e) {
            log.error("Failed to send message {}", userEvent, e);
        }
    }
}
