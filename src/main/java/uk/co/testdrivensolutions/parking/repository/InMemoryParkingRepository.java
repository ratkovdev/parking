package uk.co.testdrivensolutions.parking.repository;

import uk.co.testdrivensolutions.parking.exception.ParkingFullException;
import uk.co.testdrivensolutions.parking.exception.VehicleAlreadyParkedException;
import uk.co.testdrivensolutions.parking.model.ParkingSession;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;

import java.time.Instant;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryParkingRepository implements ParkingRepository {

    private final int capacity;
    private final BitSet parkingSpacesPool;
    private final Map<VehicleReg, ParkingSession> sessionsByReg = new HashMap<>();

    public InMemoryParkingRepository(int capacity) {
        this.capacity = capacity;
        this.parkingSpacesPool = new BitSet(capacity + 1);
    }

    @Override
    public ParkingSession allocate(VehicleReg vehicleReg, VehicleType vehicleType, Instant timeIn) {
        if (sessionsByReg.containsKey(vehicleReg)) {
            throw new VehicleAlreadyParkedException(vehicleReg);
        }
        int spaceNumber = parkingSpacesPool.nextClearBit(1);
        if (spaceNumber > capacity) {
            throw new ParkingFullException("Capacity exceeded");
        }
        parkingSpacesPool.set(spaceNumber);
        var session = new ParkingSession(vehicleReg, vehicleType, spaceNumber, timeIn);
        sessionsByReg.put(vehicleReg, session);
        return session;
    }

    @Override
    public Optional<ParkingSession> release(VehicleReg vehicleReg) {
        var session = sessionsByReg.remove(vehicleReg);
        if (session == null) {
            return Optional.empty();
        }
        parkingSpacesPool.clear(session.spaceNumber());
        return Optional.of(session);
    }

    @Override
    public int occupiedCount() {
        return sessionsByReg.size();
    }

    @Override
    public int capacity() {
        return this.capacity;
    }
}
