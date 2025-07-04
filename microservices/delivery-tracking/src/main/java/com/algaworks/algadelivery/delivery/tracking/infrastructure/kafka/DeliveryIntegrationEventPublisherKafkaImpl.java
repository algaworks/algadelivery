package com.algaworks.algadelivery.delivery.tracking.infrastructure.kafka;

import com.algaworks.algadelivery.delivery.tracking.infrastructure.event.DeliveryIntegrationEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeliveryIntegrationEventPublisherKafkaImpl implements DeliveryIntegrationEventPublisher {

    private static final String topicName = "deliveries.v1.events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void publish(Object event, String key) {
        SendResult<String, Object> result = kafkaTemplate.send(topicName, key, event).join();
        log.info("Message published: \n\tTopic: {} \n\tOffset: {}", result.getRecordMetadata().topic(),result.getRecordMetadata().offset());
    }
}
