package org.springappaston.user;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


/**
 * Integration test that verifies the user-service publishes events to Kafka when a user is created / deleted.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        classes = org.springappaston.user.UserServiceApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class UserKafkaPublishingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String TEST_TOPIC = "user-event-topic";

    @Container
    static final KafkaContainer KAFKA = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        if (!KAFKA.isRunning()) {
            KAFKA.start();
        }
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("spring.application.kafka.user-topic-name", () -> TEST_TOPIC);

        registry.add("spring.kafka.consumer.properties.spring.json.trusted.packages", () -> "*");
    }

    private Consumer<String, String> consumer;

    @BeforeAll
    void setupConsumer() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-consumer-" + UUID.randomUUID());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList(TEST_TOPIC));
    }

    @AfterAll
    void closeConsumer() {
        if (consumer != null) {
            consumer.close(Duration.ofSeconds(5));
        }
    }

    /**
     * Helper: create a user via HTTP POST and return the generated id.
     */
    private long createUserAndGetId(Map<String, Object> userPayload) throws Exception {
        String body = objectMapper.writeValueAsString(userPayload);

        var mvcResult = mockMvc.perform(post("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        String resp = mvcResult.getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(resp);
        return node.path("id").asLong();
    }

    /**
     * Poll Kafka until we find at least one record or timeout.
     */
    private List<String> pollMessages(int timeoutMs, int maxPolls) {
        List<String> results = new ArrayList<>();
        int attempts = 0;
        while (attempts < maxPolls && results.isEmpty()) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(timeoutMs));
            records.forEach(r -> results.add(r.value()));
            attempts++;
        }
        return results;
    }

    @Test
    @DisplayName("When creating a user, the service should publish a 'CREATED' event to Kafka")
    void createUser_shouldPublishCreatedEvent() throws Exception {
        Map<String, Object> user = new HashMap<>();
        user.put("id", 0);
        user.put("name", "TestCreate");
        user.put("email", "c1reate@example.com");
        user.put("age", 30);

        long id = createUserAndGetId(user);

        List<String> messages = pollMessages(1000, 5);
        assertThat(messages).isNotEmpty();

        boolean found = messages.stream().anyMatch(m -> {
            try {
                JsonNode n = objectMapper.readTree(m);
                String type = n.path("type").asText(null);
                JsonNode payload = n.path("user");
                long payloadId = payload.path("id").asLong(-1);
                return "CREATED".equalsIgnoreCase(type) && payloadId == id;
            } catch (Exception e) {
                return false;
            }
        });

        assertThat(found).as("Expected to find a CREATED event with the new user id in topic " + TEST_TOPIC).isTrue();
    }

    @Test
    @DisplayName("When deleting a user, the service should publish a 'DELETED' event to Kafka")
    void deleteUser_shouldPublishDeletedEvent() throws Exception {
        Map<String, Object> user = new HashMap<>();
        user.put("id", 0);
        user.put("name", "TestDelete");
        user.put("email", "delete@example.com");
        user.put("age", 40);

        long id = createUserAndGetId(user);

        consumer.poll(Duration.ofMillis(200));

        mockMvc.perform(delete("/user/" + id))
                .andExpect(status().isNoContent());

        List<String> messages = pollMessages(1000, 5);
        assertThat(messages).isNotEmpty();

        boolean found = messages.stream().anyMatch(m -> {
            try {
                JsonNode n = objectMapper.readTree(m);
                String type = n.path("type").asText(null);
                JsonNode payload = n.path("user");
                long payloadId = payload.path("id").asLong(-1);
                return "DELETED".equalsIgnoreCase(type) && payloadId == id;
            } catch (Exception e) {
                return false;
            }
        });

        assertThat(found).as("Expected to find a DELETED event with the user id in topic " + TEST_TOPIC).isTrue();
    }
}

