package com.algaworks.algadelivery.courier.management.infrastructure.kafka;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = {
        "deliveries.v1.events"
},
        groupId = "courier-management"
)
@Slf4j
@RequiredArgsConstructor
public class KafkaDeliveriesMessageHandler {

    @KafkaHandler(isDefault = true)
    public void handle(@Payload Object message,
                       @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String messageKey,
                       @Header(value = KafkaHeaders.OFFSET, required = false) String messageOffset) {
        log.info(String.format("""
				Message ignored:
				key=%s
				offset=%s
				payload=%s
				""", messageKey, messageOffset, message));
    }


}
