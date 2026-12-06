package uk.co.testdrivensolutions.parking.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.co.testdrivensolutions.parking.RandomVehicleRegGenerator;
import uk.co.testdrivensolutions.parking.exception.ParkingFullException;
import uk.co.testdrivensolutions.parking.exception.VehicleAlreadyParkedException;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

public class SynchronizedParkingRepositoryTest {
    private ParkingRepository repository;
    private static final int CAPACITY = 100;
    private static final int THREADS_COUNT = 200;
    private static final long TIMEOUT_SECONDS = 10;
    private static final Instant START_TIME = Instant.parse("2026-12-05T10:00:00Z");

    @BeforeEach
    void setUp() {
        repository = new SynchronizedParkingRepository(new InMemoryParkingRepository(CAPACITY));
    }

    @Test
    void parallelParkingFillsEverySpaceExactlyOnce() throws Exception {
        var cars = RandomVehicleRegGenerator.distinct(THREADS_COUNT);
        var spaces = runConcurrently(cars, this::tryAllocate);
        var assigned = spaces.stream().filter(Objects::nonNull).toList();
        assertThat(assigned).containsExactlyInAnyOrderElementsOf(spacesList());
        assertThat(repository.occupiedCount()).isEqualTo(CAPACITY);
    }

    @Test
    void sameVehicleParkedInParallelGetsOnlyOneSpace() throws Exception {
        var reg = RandomVehicleRegGenerator.next();
        var spaces = runConcurrently(Collections.nCopies(THREADS_COUNT, reg), this::tryAllocate);
        assertThat(spaces.stream().filter(Objects::nonNull)).containsExactly(1);
        assertThat(repository.occupiedCount()).isEqualTo(1);
    }

    @Test
    void parallelParkAndReleaseLeavesConsistentState() throws Exception {
        var regs = RandomVehicleRegGenerator.distinct(THREADS_COUNT);
        runConcurrently(regs, reg -> {
            if (tryAllocate(reg) != null) {
                assertThat(repository.release(reg)).isPresent();
            }
            return null;
        });

        assertThat(repository.occupiedCount()).isZero();
        var refill = RandomVehicleRegGenerator.distinct(CAPACITY).stream()
                .map(reg -> repository.allocate(reg, VehicleType.SMALL, START_TIME).spaceNumber())
                .toList();
        assertThat(refill).containsExactlyElementsOf(spacesList());
    }

    private Integer tryAllocate(VehicleReg reg) {
        try {
            return repository.allocate(reg, VehicleType.SMALL, START_TIME).spaceNumber();
        } catch (ParkingFullException | VehicleAlreadyParkedException e) {
            return null;
        }
    }

    private static List<Integer> spacesList() {
        List<Integer> spaces = new ArrayList<>();
        for (int space = 1; space <= CAPACITY; space++) {
            spaces.add(space);
        }
        return spaces;
    }

    private static <T, R> List<R> runConcurrently(List<T> inputs, Function<T, R> action) throws Exception {
        var ready = new CountDownLatch(inputs.size());
        var start = new CountDownLatch(1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<R>> futures = new ArrayList<>();
            for (T input : inputs) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    return action.apply(input);
                }));
            }
            assertThat(ready.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            List<R> results = new ArrayList<>();
            for (Future<R> future : futures) {
                results.add(future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            }
            return results;
        }

    }
}
