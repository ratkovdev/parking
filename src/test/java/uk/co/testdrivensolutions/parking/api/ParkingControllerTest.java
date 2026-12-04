package uk.co.testdrivensolutions.parking.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import uk.co.testdrivensolutions.parking.ClockHelper;
import uk.co.testdrivensolutions.parking.repository.InMemoryParkingRepository;
import uk.co.testdrivensolutions.parking.service.ParkingServiceImpl;
import uk.co.testdrivensolutions.parking.service.PricingPolicyImpl;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

public class ParkingControllerTest {
    private static final int CAPACITY = 2;
    private static final Instant START_TIME = Instant.parse("2026-12-03T10:00:00Z");

    private ClockHelper clock;
    private MockMvcTester mvc;

    @BeforeEach
    void setUp() {
        clock = new ClockHelper(START_TIME);
        var service = new ParkingServiceImpl(
                new InMemoryParkingRepository(CAPACITY), clock, new PricingPolicyImpl());
        mvc = MockMvcTester.create(MockMvcBuilders
                .standaloneSetup(new ParkingController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build());
    }

    @Test
    void parkCheckStatusAndBillVehicleEndToEnd() {
        assertThat(status()).hasStatusOk()
                .bodyJson().isStrictlyEqualTo("""
                        {"availableSpaces": 2, "occupiedSpaces": 0}
                        """);

        assertThat(park("AA12BBB", 2)).hasStatus(HttpStatus.CREATED)
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().isStrictlyEqualTo("""
                        {"vehicleReg": "AA12BBB", "timeIn": "2026-12-03T10:00:00Z", "spaceNumber": 1}
                        """);

        assertThat(status()).hasStatusOk()
                .bodyJson().isStrictlyEqualTo("""
                        {"availableSpaces": 1, "occupiedSpaces": 1}
                        """);

        clock.advance(Duration.ofMinutes(7));

        assertThat(bill("AA12BBB")).hasStatusOk()
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().isStrictlyEqualTo("""
                        {
                          "vehicleReg": "AA12BBB",
                          "vehicleCharge": 2.40,
                          "timeIn": "2026-12-03T10:00:00Z",
                          "timeOut": "2026-12-03T10:07:00Z"
                        }
                        """);

        assertThat(status()).hasStatusOk()
                .bodyJson().isStrictlyEqualTo("""
                        {"availableSpaces": 2, "occupiedSpaces": 0}
                        """);
    }

    @Test
    void returnsProblemDetailForEveryRejectedRequest() {
        assertThat(park("AA-12", 7)).hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isStrictlyEqualTo("""
                        {
                          "title": "Invalid request",
                          "status": 400,
                          "detail": "Request validation failed",
                          "errors": {
                            "vehicleReg": "must be two letters, then two digits, then 3 letters, without spaces",
                            "vehicleType": "must be less than or equal to 3"
                          }
                        }
                        """);
    }

    private MvcTestResult status() {
        return mvc.get().uri("/parking").exchange();
    }

    private MvcTestResult park(String vehicleReg, int vehicleType) {
        return post("/parking", """
                {"vehicleReg": "%s", "vehicleType": %d}
                """.formatted(vehicleReg, vehicleType));
    }

    private MvcTestResult bill(String vehicleReg) {
        return post("/parking/bill", """
                {"vehicleReg": "%s"}
                """.formatted(vehicleReg));
    }

    private MvcTestResult post(String uri, String body) {
        return mvc.post().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }
}
