package uk.co.testdrivensolutions.parking.api.dto;

import uk.co.testdrivensolutions.parking.model.ParkingStatus;

public record ParkingStatusResponse(int availableSpaces, int occupiedSpaces) {
    public static ParkingStatusResponse convert(ParkingStatus status) {
        return new ParkingStatusResponse(status.availableSpaces(), status.occupiedSpaces());
    }
}
