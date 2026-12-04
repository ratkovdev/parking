package uk.co.testdrivensolutions.parking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.co.testdrivensolutions.parking.exception.ParkingFullException;
import uk.co.testdrivensolutions.parking.exception.VehicleAlreadyParkedException;
import uk.co.testdrivensolutions.parking.model.ParkingSession;
import uk.co.testdrivensolutions.parking.model.ParkingStatus;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;
import uk.co.testdrivensolutions.parking.repository.InMemoryParkingRepository;
import uk.co.testdrivensolutions.parking.service.ParkingService;
import uk.co.testdrivensolutions.parking.service.ParkingServiceImpl;
import uk.co.testdrivensolutions.parking.service.PricingPolicy;
import uk.co.testdrivensolutions.parking.service.PricingPolicyImpl;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class ParkingServiceImplTest {
    private ParkingService parkingService;

    private static final int CAPACITY = 5;
    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @BeforeEach
    void setUp() {
        var clock = Clock.fixed(NOW, ZoneOffset.UTC);
        parkingService = new ParkingServiceImpl(new InMemoryParkingRepository(CAPACITY), clock, new PricingPolicyImpl());
    }

    @Test
    void statusOfEmptyCarParkHasAllSpacesAvailable() {
        assertThat(parkingService.status()).isEqualTo(new ParkingStatus(CAPACITY, 0));
    }

    @Test
    void parkReturnsSessionWithFirstSpaceAndCurrentTime() {
        var session = parkingService.park(VehicleReg.fromString("AB12CDE"), VehicleType.SMALL);
        assertThat(session).isEqualTo(
                new ParkingSession(VehicleReg.fromString("AB12CDE"), VehicleType.SMALL, 1, NOW));
    }

    @Test
    void parkReturnsSessionWithSecondSpaceAndCurrentTime() {
        parkingService.park(VehicleReg.fromString("AB11CDE"), VehicleType.SMALL);
        var session2 = parkingService.park(VehicleReg.fromString("AB22CDE"), VehicleType.LARGE);
        assertThat(session2).isEqualTo(
                new ParkingSession(VehicleReg.fromString("AB22CDE"), VehicleType.LARGE, 2, NOW));
    }

    @Test
    void parkingStatus() {
        parkingService.park(VehicleReg.fromString("AB11CDE"), VehicleType.SMALL);
        assertThat(parkingService.status()).isEqualTo(new ParkingStatus(CAPACITY - 1, 1));
        parkingService.park(VehicleReg.fromString("AB22CDE"), VehicleType.LARGE);
        assertThat(parkingService.status()).isEqualTo(new ParkingStatus(CAPACITY - 2, 2));
    }

    @Test
    void parkRejectsVehicleWhenNoSpaceAvailable() {
        var regs = RandomVehicleReg.distinct(CAPACITY + 1);
        for (int i = 0; i < CAPACITY; i++) {
            parkingService.park(regs.get(i), VehicleType.SMALL);
        }
        var newcomer = regs.get(CAPACITY);
        assertThatThrownBy(() -> parkingService.park(newcomer, VehicleType.SMALL))
                .isInstanceOf(ParkingFullException.class);
        assertThat(parkingService.status()).isEqualTo(new ParkingStatus(0, CAPACITY));
    }

    @Test
    void parkRejectsVehicleAlreadyParkedEvenWithDifferentFormatting() {
        parkingService.park(VehicleReg.fromString("AB11CDE"), VehicleType.SMALL);
        assertThatThrownBy(() -> parkingService.park(VehicleReg.fromString("AB11CDE"), VehicleType.LARGE))
                .isInstanceOf(VehicleAlreadyParkedException.class).hasMessageContaining("AB11CDE");

    }
}
