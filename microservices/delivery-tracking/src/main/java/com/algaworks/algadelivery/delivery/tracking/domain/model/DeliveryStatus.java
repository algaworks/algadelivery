package com.algaworks.algadelivery.delivery.tracking.domain.model;

import java.util.Arrays;
import java.util.List;

public enum DeliveryStatus {
    DRAFT,
    WAITING_FOR_ASSIGNMENT(DRAFT),
    WAITING_FOR_COURIER(WAITING_FOR_ASSIGNMENT),
    IN_TRANSIT_TO_RECIPIENT(WAITING_FOR_COURIER),
    DELIVERED(IN_TRANSIT_TO_RECIPIENT);

    private final List<DeliveryStatus> previousStatuses;

    DeliveryStatus(DeliveryStatus... previousStatuses) {
        this.previousStatuses = Arrays.asList(previousStatuses);
    }

    public boolean canNotChangeTo(DeliveryStatus newStatus) {
        DeliveryStatus currentStatus = this;
        return !newStatus.previousStatuses.contains(currentStatus);
    }

    public boolean canChangeTo(DeliveryStatus newStatus) {
        return !canNotChangeTo(newStatus);
    }
}