package uk.co.testdrivensolutions.parking.service;

import uk.co.testdrivensolutions.parking.model.VehicleType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

public class PricingPolicyImpl implements PricingPolicy {

    private static final BigDecimal SURCHARGE = new BigDecimal("1.00");
    private static final long SURCHARGE_INTERVAL_MINUTES = 5;

    @Override
    public BigDecimal charge(VehicleType vehicleType, Duration duration) {
        if (duration.isNegative()) {
            throw new IllegalArgumentException("duration must not be negative, was " + duration);
        }
        long fullMinutes = duration.toMinutes();
        boolean hasPartialMinute = !duration.minusMinutes(fullMinutes).isZero();
        long billableMinutes = hasPartialMinute ? fullMinutes + 1 : fullMinutes;
        var timeCharge = vehicleType.ratePerMinute().multiply(BigDecimal.valueOf(billableMinutes));
        var surcharge = SURCHARGE.multiply(BigDecimal.valueOf(billableMinutes / SURCHARGE_INTERVAL_MINUTES));
        return timeCharge.add(surcharge).setScale(2, RoundingMode.HALF_UP);
    }
}
