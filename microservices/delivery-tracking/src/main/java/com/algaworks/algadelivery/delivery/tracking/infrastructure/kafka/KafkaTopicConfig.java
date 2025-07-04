package com.algaworks.algadelivery.delivery.tracking.infrastructure.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic productsTopic() {
        return TopicBuilder.name("deliveries.v1.events")
                .partitions(3) //3 consumers possiveis
                .replicas(1) // nó único
                .build();
    }

}
