package org.fl.authservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopics {

    public static final String USER_REGISTER_TOPIC = "loanapp.auth.user-register.v1";

    @Bean
    NewTopic userRegisterTopic() {
        return TopicBuilder.name(USER_REGISTER_TOPIC).partitions(3).replicas(1).build();
    }
}
