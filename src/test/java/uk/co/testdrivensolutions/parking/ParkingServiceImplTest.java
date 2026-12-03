package uk.co.testdrivensolutions.parking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.co.testdrivensolutions.parking.model.ParkingStatus;
import uk.co.testdrivensolutions.parking.repository.InMemoryParkingRepository;
import uk.co.testdrivensolutions.parking.service.ParkingService;
import uk.co.testdrivensolutions.parking.service.ParkingServiceImpl;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

public class ParkingServiceImplTest {
    private ParkingService parkingService;

    private static final int CAPACITY = 5;
    private static final Instant NOW = Instant.now();

    @BeforeEach
    void setUp() {
        var clock = Clock.fixed(NOW, ZoneOffset.UTC);
        parkingService = new ParkingServiceImpl(new InMemoryParkingRepository(CAPACITY), clock);
    }

    @Test
    void statusOfEmptyCarParkHasAllSpacesAvailable() {
        assertThat(parkingService.status()).isEqualTo(new ParkingStatus(CAPACITY, 0));
    }
}
