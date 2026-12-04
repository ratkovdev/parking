package uk.co.testdrivensolutions.parking.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Bill(
        VehicleReg vehicleReg,
        BigDecimal charge,
        Instant timeIn,
        Instant timeOut) {
    public static Bill convert(ParkingSession session, BigDecimal charge, Instant timeOut) {
        return new Bill(session.vehicleReg(), charge, session.timeIn(), timeOut);
    }
}
