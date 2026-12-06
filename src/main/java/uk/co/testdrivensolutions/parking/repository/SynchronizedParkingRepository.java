package uk.co.testdrivensolutions.parking.repository;

import uk.co.testdrivensolutions.parking.model.ParkingSession;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;

import java.time.Instant;
import java.util.Optional;

public class SynchronizedParkingRepository implements ParkingRepository {
    private final ParkingRepository repository;

    public SynchronizedParkingRepository(ParkingRepository repository) {
        this.repository = repository;
    }

    @Override
    public synchronized ParkingSession allocate(VehicleReg vehicleReg, VehicleType vehicleType, Instant timeIn) {
        return repository.allocate(vehicleReg, vehicleType, timeIn);
    }

    @Override
    public synchronized Optional<ParkingSession> release(VehicleReg vehicleReg) {
        return repository.release(vehicleReg);
    }

    @Override
    public synchronized int occupiedCount() {
        return repository.occupiedCount();
    }

    @Override
    public int capacity() {
        return repository.capacity();
    }
}
