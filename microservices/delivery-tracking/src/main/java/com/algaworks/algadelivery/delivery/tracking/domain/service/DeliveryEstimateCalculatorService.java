package com.algaworks.algadelivery.delivery.tracking.domain.service;

import com.algaworks.algadelivery.delivery.tracking.domain.model.ContactPoint;
import com.algaworks.algadelivery.delivery.tracking.domain.model.DeliveryEstimate;

public interface DeliveryEstimateCalculatorService {
    DeliveryEstimate estimateTravel(ContactPoint sender, ContactPoint receiver);
}
