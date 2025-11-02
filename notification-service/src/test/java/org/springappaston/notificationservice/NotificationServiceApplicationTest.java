package org.springappaston.notificationservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.internet.MimeMessage;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springappaston.notificationservice.dto.UserDto;
import org.springappaston.notificationservice.dto.UserEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "SMTP_HOST=localhost",
        "SMTP_USER=test",
        "SMTP_PASS=test",
        "SMTP_PORT=25"
}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class NotificationServiceApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JavaMailSender mailSender;

    private final ObjectMapper objectMapper = new ObjectMapper();
    static final KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.4.0")
    ).withKraft();

    @BeforeAll
    static void startContainer() {
        kafka.start();
    }

    @BeforeEach
    void setUpMocks() {
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @AfterAll
    static void stopContainer() {
        kafka.stop();
    }

    @DynamicPropertySource
    static void registerKafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }


    /**
     * Test 1 — MVC path:
     * Call the controller endpoint /sendMessage with a UserEvent JSON.
     * Controller delegates to service.notify(...) which should call JavaMailSender.
     */
    @Test
    public void whenPostToSendMessage_thenServiceIsInvoked_andMailSent() throws Exception {
        UserDto dto = new UserDto(111, "MVC User", "mvc@example.com", 28);
        UserEvent event = new UserEvent(UserEvent.Type.CREATED, dto, "traceId");

        String body = objectMapper.writeValueAsString(event);

        mockMvc.perform(post("/sendMessage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(mailSender, timeout(2000).times(1)).send(any(MimeMessage.class));
    }

    /**
     * Test 2 — Kafka path:
     * Produce a UserEvent JSON to 'user-event-topic' and verify the KafkaListener consumes it
     * and triggers JavaMailSender.
     */
    @Test
    public void whenProduceToKafkaTopic_thenListenerConsumes_andMailSent() throws Exception {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        ProducerFactory<String, UserEvent> pf = new DefaultKafkaProducerFactory<>(props);
        KafkaTemplate<String, UserEvent> kafkaTemplate = new KafkaTemplate<>(pf);
        kafkaTemplate.setDefaultTopic("user-event-topic");

        UserDto dto = new UserDto(222, "Kafka User", "kafka@example.com", 35);
        UserEvent event = new UserEvent(UserEvent.Type.CREATED, dto, "traceId");

        kafkaTemplate.sendDefault(event).get();

        verify(mailSender, timeout(5000).times(1)).send(any(MimeMessage.class));
    }
}
