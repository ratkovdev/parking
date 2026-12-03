package uk.co.testdrivensolutions.parking.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import uk.co.testdrivensolutions.parking.api.dto.*;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;
import uk.co.testdrivensolutions.parking.service.ParkingService;

public class ParkingController {
    private final ParkingService parkingService;


    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @GetMapping("/parking")
    public ParkingStatusResponse status() {
        return ParkingStatusResponse.convert(parkingService.status());
    }

    @PostMapping("/parking")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkResponse park(ParkRequest parkRequest) {
        return ParkResponse.convert(parkingService.park(VehicleReg.fromString(parkRequest.vehicleReg()), VehicleType.fromCode(parkRequest.vehicleType())));
    }

    @PostMapping("/bill")
    public BillResponse bill(BillRequest request) {
        return BillResponse.convert(parkingService.bill(VehicleReg.fromString(request.vehicleReg())));
    }


}
