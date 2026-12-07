package org.fl.authservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${kafka.topics.user-registered}")
    private String userRegisterTopic;

    @Bean
    public NewTopic userRegisterTopic() {
        return TopicBuilder
                .name(userRegisterTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}