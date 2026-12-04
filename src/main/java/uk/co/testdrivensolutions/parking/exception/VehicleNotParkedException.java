package uk.co.testdrivensolutions.parking.exception;

import uk.co.testdrivensolutions.parking.model.VehicleReg;

public class VehicleNotParkedException extends ParkingException {
    public VehicleNotParkedException(VehicleReg vehicleReg) {
        super("Vehicle " + vehicleReg + " is not parked");
    }
}
