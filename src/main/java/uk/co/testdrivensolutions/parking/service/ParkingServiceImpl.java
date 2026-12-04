package uk.co.testdrivensolutions.parking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.co.testdrivensolutions.parking.model.*;
import uk.co.testdrivensolutions.parking.repository.ParkingRepository;

import java.time.Clock;

public class ParkingServiceImpl implements ParkingService {

    private static final Logger log = LoggerFactory.getLogger(ParkingServiceImpl.class);

    private final ParkingRepository parkingRepository;
    private final Clock clock;

    public ParkingServiceImpl(ParkingRepository parkingRepository, Clock clock) {
        this.parkingRepository = parkingRepository;
        this.clock = clock;
    }

    @Override
    public ParkingSession park(VehicleReg vehicleReg, VehicleType vehicleType) {
        log.info("Park requested: reg={}, type={}", vehicleReg, vehicleType);
        var session = parkingRepository.allocate(vehicleReg, vehicleType, clock.instant());
        log.info("Vehicle parked: reg={}, type={}, space={}, timeIn={}",
                session.vehicleReg(), session.vehicleType(), session.spaceNumber(), session.timeIn());
        return session;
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
