package com.algaworks.algadelivery.delivery.tracking.domain.event;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class DeliveryFulfilledEvent {
    private OffsetDateTime occurredAt;
    private UUID deliveryId;
}