package uk.co.testdrivensolutions.parking.model;

import java.time.Instant;

public record ParkingSession(
        VehicleReg vehicleReg,
        VehicleType vehicleType,
        int spaceNumber,
        Instant timeIn) {
}
