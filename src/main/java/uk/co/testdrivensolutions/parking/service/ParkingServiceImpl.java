package uk.co.testdrivensolutions.parking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.testdrivensolutions.parking.exception.VehicleNotParkedException;
import uk.co.testdrivensolutions.parking.model.*;
import uk.co.testdrivensolutions.parking.repository.ParkingRepository;

import java.time.Clock;
import java.time.Duration;

@Service
public class ParkingServiceImpl implements ParkingService {

    private static final Logger log = LoggerFactory.getLogger(ParkingServiceImpl.class);

    private final ParkingRepository parkingRepository;
    private final Clock clock;
    private final PricingPolicy pricingPolicy;

    public ParkingServiceImpl(ParkingRepository parkingRepository, Clock clock, PricingPolicy pricingPolicy) {
        this.parkingRepository = parkingRepository;
        this.clock = clock;
        this.pricingPolicy = pricingPolicy;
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
        log.debug("Bill requested: reg={}", vehicleReg);
        var session = parkingRepository.release(vehicleReg)
                .orElseThrow(() -> new VehicleNotParkedException(vehicleReg));
        var timeOut = clock.instant();
        var duration = Duration.between(session.timeIn(), timeOut);
        var charge = pricingPolicy.charge(session.vehicleType(), duration);
        log.info("Vehicle billed: reg={}, space={}, duration={}, charge={}",
                session.vehicleReg(), session.spaceNumber(), duration, charge);
        return Bill.convert(session, charge, timeOut);
    }

    @Override
    public ParkingStatus status() {
        var capacity = parkingRepository.capacity();
        var occupied = parkingRepository.occupiedCount();
        return new ParkingStatus(capacity - occupied, occupied);
    }

}
