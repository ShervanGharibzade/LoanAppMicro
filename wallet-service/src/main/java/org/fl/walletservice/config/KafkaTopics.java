package org.fl.walletservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopics {

    @Value("${kafka.topics.funds.reserved}")
    private String fundsReserved;

    @Value("${kafka.topics.funds.reject}")
    private String fundsRejectTopic;

    @Bean
    NewTopic fundsReservedTopic() {
        return TopicBuilder.name(fundsReserved).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic fundsRejectedTopic() {
        return TopicBuilder.name(fundsRejectTopic).partitions(3).replicas(1).build();
    }
}
