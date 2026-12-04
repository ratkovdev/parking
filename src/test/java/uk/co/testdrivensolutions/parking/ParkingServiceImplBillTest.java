package uk.co.testdrivensolutions.parking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.co.testdrivensolutions.parking.model.Bill;
import uk.co.testdrivensolutions.parking.model.ParkingStatus;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;
import uk.co.testdrivensolutions.parking.repository.InMemoryParkingRepository;
import uk.co.testdrivensolutions.parking.service.ParkingService;
import uk.co.testdrivensolutions.parking.service.ParkingServiceImpl;
import uk.co.testdrivensolutions.parking.service.PricingPolicyImpl;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

public class ParkingServiceImplBillTest {

    private static final int CAPACITY = 5;
    private static final Instant START_TIME = Instant.parse("2026-12-03T10:00:00Z");
    private ClockHelper clock;
    private ParkingService parkingService;

    @BeforeEach
    void setUp() {
        clock = new ClockHelper(START_TIME);
        parkingService = new ParkingServiceImpl(
                new InMemoryParkingRepository(CAPACITY), clock, new PricingPolicyImpl());
    }

    @Test
    void statusOfEmptyCarParkHasAllSpacesAvailable() {
        assertThat(parkingService.status()).isEqualTo(new ParkingStatus(CAPACITY, 0));
    }

    @Test
    void billReturnsRegTimesAndChargeForStayDifferentSizes() {
        Duration parkDurationBase = Duration.ofMinutes(7);
        var sessionSmall = parkingService.park(VehicleReg.fromString("AB12CDE"), VehicleType.SMALL);
        var sessionMedium = parkingService.park(VehicleReg.fromString("AB22CDE"), VehicleType.MEDIUM);
        var sessionLarge = parkingService.park(VehicleReg.fromString("AB33CDE"), VehicleType.LARGE);
        clock.advance(parkDurationBase);
        var billSmall = parkingService.bill(sessionSmall.vehicleReg());
        assertThat(billSmall).isEqualTo(new Bill(
                sessionSmall.vehicleReg(), new BigDecimal("1.70"), START_TIME, START_TIME.plus(parkDurationBase)));

        clock.advance(Duration.ofMinutes(5));
        var billMedium = parkingService.bill(sessionMedium.vehicleReg());
        assertThat(billMedium).isEqualTo(new Bill(
                sessionMedium.vehicleReg(), new BigDecimal("4.40"), START_TIME, START_TIME.plus(parkDurationBase.plusMinutes(5))));

        clock.advance(Duration.ofMinutes(5));
        var billLarge = parkingService.bill(sessionLarge.vehicleReg());
        assertThat(billLarge).isEqualTo(new Bill(
                sessionLarge.vehicleReg(), new BigDecimal("9.80"), START_TIME, START_TIME.plus(parkDurationBase.plusMinutes(10))));
    }

}
