package com.algaworks.algadelivery.delivery.tracking.infrastructure.event;

public interface DeliveryIntegrationEventPublisher {
    void publish(Object event, String key);
}
