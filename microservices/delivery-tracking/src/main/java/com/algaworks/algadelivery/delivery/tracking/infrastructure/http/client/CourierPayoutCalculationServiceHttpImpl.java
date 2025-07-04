package com.algaworks.algadelivery.delivery.tracking.infrastructure.http.client;

import com.algaworks.algadelivery.delivery.tracking.domain.exception.DomainException;
import com.algaworks.algadelivery.delivery.tracking.domain.service.CourierPayoutCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourierPayoutCalculationServiceHttpImpl implements CourierPayoutCalculationService {

    private final CourierAPIClient courierAPIClient;

    @Override
    public BigDecimal calculatePayout(Double distanceInKm) {
        CourierPayoutModel courierPayoutModel;
        try {
            courierPayoutModel = courierAPIClient.payoutCalculation(
                    new CourierPayoutCalculateRequest(distanceInKm)
            );
        } catch (Exception e) {
            throw new DomainException("Error occurred when calculating payout", e);
        }
        return courierPayoutModel.getPayoutFee();
    }
}
