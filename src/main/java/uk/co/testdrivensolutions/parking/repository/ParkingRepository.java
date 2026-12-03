package uk.co.testdrivensolutions.parking.repository;

import uk.co.testdrivensolutions.parking.model.ParkingSession;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;

import java.time.Instant;
import java.util.Optional;

public interface ParkingRepository {

    ParkingSession allocate(VehicleReg vehicleReg, VehicleType vehicleType, Instant timeIn);

    Optional<ParkingSession> release(VehicleReg vehicleReg);

    int occupiedCount();

    int capacity();
}
