package uk.co.testdrivensolutions.parking.repository;

import uk.co.testdrivensolutions.parking.model.ParkingSession;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;

import java.time.Instant;
import java.util.Optional;

public class InMemoryParkingRepository implements ParkingRepository {
    @Override
    public ParkingSession allocate(VehicleReg vehicleReg, VehicleType vehicleType, Instant timeIn) {
        return null;
    }

    @Override
    public Optional<ParkingSession> release(VehicleReg vehicleReg) {
        return Optional.empty();
    }

    @Override
    public int occupiedCount() {
        return 0;
    }

    @Override
    public int capacity() {
        return 0;
    }
}
