package uk.co.testdrivensolutions.parking.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Bill(
        VehicleReg vehicleReg,
        BigDecimal charge,
        Instant timeIn,
        Instant timeOut) {
}
