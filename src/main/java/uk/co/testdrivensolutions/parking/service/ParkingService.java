package uk.co.testdrivensolutions.parking.service;

import uk.co.testdrivensolutions.parking.model.*;

public interface ParkingService {
    ParkingSession park(VehicleReg vehicleReg, VehicleType vehicleType);

    Bill bill(VehicleReg vehicleReg);

    ParkingStatus status();
}
