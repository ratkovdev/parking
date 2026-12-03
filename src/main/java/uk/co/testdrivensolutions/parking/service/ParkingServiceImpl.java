package uk.co.testdrivensolutions.parking.service;

import uk.co.testdrivensolutions.parking.model.*;
import uk.co.testdrivensolutions.parking.repository.ParkingRepository;

import java.time.Clock;

public class ParkingServiceImpl implements ParkingService {

    private final ParkingRepository parkingRepository;
    private final Clock clock;

    public ParkingServiceImpl(ParkingRepository parkingRepository, Clock clock) {
        this.parkingRepository = parkingRepository;
        this.clock = clock;
    }

    @Override
    public ParkingSession park(VehicleReg vehicleReg, VehicleType vehicleType) {
        return parkingRepository.allocate(vehicleReg, vehicleType, clock.instant());
    }

    @Override
    public Bill bill(VehicleReg vehicleReg) {
        return null;
    }

    @Override
    public ParkingStatus status() {
        var capacity = parkingRepository.capacity();
        var occupied = parkingRepository.occupiedCount();
        return new ParkingStatus(capacity - occupied, occupied);
    }
}
