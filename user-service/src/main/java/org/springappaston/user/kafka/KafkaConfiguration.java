package org.springappaston.user.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfiguration {

    @Bean
    public NewTopic topic(@Value("${spring.application.kafka.user-topic-name}") String topicName) {
        return new NewTopic(
                topicName, 1, (short) 1);
    }
}
