package com.algaworks.algadelivery.delivery.tracking.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class DeliveryAssignedEvent {
    private OffsetDateTime occurredAt;
    private UUID deliveryId;
}