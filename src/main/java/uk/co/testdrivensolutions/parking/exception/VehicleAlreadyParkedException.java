package uk.co.testdrivensolutions.parking.exception;

import uk.co.testdrivensolutions.parking.model.VehicleReg;

public class VehicleAlreadyParkedException extends ParkingException {
    public VehicleAlreadyParkedException(VehicleReg vehicleReg) {
        super("Vehicle " + vehicleReg + " is already parked");
    }
}
