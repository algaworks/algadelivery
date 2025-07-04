package com.algaworks.algadelivery.delivery.tracking.infrastructure.fake;

import com.algaworks.algadelivery.delivery.tracking.domain.model.ContactPoint;
import com.algaworks.algadelivery.delivery.tracking.domain.model.DeliveryEstimate;
import com.algaworks.algadelivery.delivery.tracking.domain.service.DeliveryEstimateCalculatorService;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class DeliveryEstimateCalculatorServiceFakeImpl implements DeliveryEstimateCalculatorService {
    @Override
    public DeliveryEstimate estimateTravel(ContactPoint sender, ContactPoint receiver) {
        return new DeliveryEstimate(
                Duration.ofHours(5),
                3.1
        );
    }
}
