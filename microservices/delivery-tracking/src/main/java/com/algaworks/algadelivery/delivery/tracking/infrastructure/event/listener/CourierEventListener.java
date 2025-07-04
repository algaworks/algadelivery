package com.algaworks.algadelivery.delivery.tracking.infrastructure.event.listener;

import com.algaworks.algadelivery.delivery.tracking.domain.event.DeliveryAssignedEvent;
import com.algaworks.algadelivery.delivery.tracking.domain.event.DeliveryFulfilledEvent;
import com.algaworks.algadelivery.delivery.tracking.domain.event.DeliveryPlacedEvent;
import com.algaworks.algadelivery.delivery.tracking.domain.event.DeliveryStartedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CourierEventListener {

    @EventListener
    public void handle(DeliveryPlacedEvent event) {
        log.info(event.toString());
    }
    @EventListener
    public void handle(DeliveryAssignedEvent event) {
        log.info(event.toString());
    }
    @EventListener
    public void handle(DeliveryFulfilledEvent event) {
        log.info(event.toString());
    }

    public void handle(DeliveryStartedEvent event) {
        log.info(event.toString());
    }

}
