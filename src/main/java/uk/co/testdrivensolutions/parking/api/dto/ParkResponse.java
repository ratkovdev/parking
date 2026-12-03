package uk.co.testdrivensolutions.parking.api.dto;

import uk.co.testdrivensolutions.parking.model.ParkingSession;

import java.time.Instant;

public record ParkResponse(String vehicleReg, Instant timeIn, int spaceNumber) {

    public static ParkResponse convert(ParkingSession session) {
        return new ParkResponse(
                session.vehicleReg().regNumber(),
                session.timeIn(),
                session.spaceNumber());
    }
}
