package uk.co.testdrivensolutions.parking.model;

public record ParkingStatus(int availableSpaces, int occupiedSpaces) {
    public ParkingStatus {
        if (availableSpaces < 0 || occupiedSpaces < 0) {
            throw new IllegalArgumentException("space counts must not be negative");
        }
    }

    public static ParkingStatus of(int capacity, int occupied) {
        return new ParkingStatus(capacity - occupied, occupied);
    }
}
