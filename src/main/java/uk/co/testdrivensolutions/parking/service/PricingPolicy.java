package uk.co.testdrivensolutions.parking.service;

import uk.co.testdrivensolutions.parking.model.VehicleType;

import java.math.BigDecimal;
import java.time.Duration;

public interface PricingPolicy {
    BigDecimal charge(VehicleType vehicleType, Duration duration);
}
