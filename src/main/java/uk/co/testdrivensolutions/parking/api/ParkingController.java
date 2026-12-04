package uk.co.testdrivensolutions.parking.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import uk.co.testdrivensolutions.parking.api.dto.*;
import uk.co.testdrivensolutions.parking.model.VehicleReg;
import uk.co.testdrivensolutions.parking.model.VehicleType;
import uk.co.testdrivensolutions.parking.service.ParkingService;

@RestController
@RequestMapping("/parking")
@Tag(name = "Parking", description = "Car park space allocation and billing")
public class ParkingController {
    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @GetMapping
    @Operation(summary = "Gets available and occupied number of spaces")
    @ApiResponse(responseCode = "200", description = "Parking current status")
    public ParkingStatusResponse status() {
        return ParkingStatusResponse.convert(parkingService.status());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Parks a given vehicle in the first available space and returns the vehicle and its space number")
    @ApiResponse(responseCode = "201", description = "Vehicle parked")
    public ParkResponse park(@Valid @RequestBody ParkRequest parkRequest) {
        return ParkResponse.convert(parkingService.park(VehicleReg.fromString(parkRequest.vehicleReg()), VehicleType.fromCode(parkRequest.vehicleType())));
    }

    @PostMapping("/bill")
    @Operation(summary = "Frees up this vehicles space and return its final charge from its parking time until now")
    @ApiResponse(responseCode = "200", description = "Vehicle billed and space released")
    public BillResponse bill(@Valid @RequestBody BillRequest request) {
        return BillResponse.convert(parkingService.bill(VehicleReg.fromString(request.vehicleReg())));
    }


}
