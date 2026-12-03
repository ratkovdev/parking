package uk.co.testdrivensolutions.parking.api.dto;

import java.time.Instant;

public record ParkResponse(String vehicleReg, Instant timeIn, int spaceNumber) {
}
