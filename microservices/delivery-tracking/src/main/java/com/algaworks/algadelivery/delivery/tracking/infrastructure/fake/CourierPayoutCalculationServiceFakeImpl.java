package com.algaworks.algadelivery.delivery.tracking.infrastructure.fake;

import com.algaworks.algadelivery.delivery.tracking.domain.service.CourierPayoutCalculationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

//@Service
public class CourierPayoutCalculationServiceFakeImpl implements CourierPayoutCalculationService {
    @Override
    public BigDecimal calculatePayout(Double distanceInKm) {
        return BigDecimal.ONE; //TODO implement with REST
    }
}
