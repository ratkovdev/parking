package uk.co.testdrivensolutions.parking.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import uk.co.testdrivensolutions.parking.api.validation.VehicleRegistrationValidation;


public record ParkRequest(
        @Schema(description = "Reg number of the parked vehicle", example = "AA12BBB")
        @VehicleRegistrationValidation
        String vehicleReg,
        @Schema(description = "Vehicle type: 1 = small, 2 = medium, 3 = large",
                example = "1", allowableValues = {"1", "2", "3"})
        @NotNull
        @Min(1) @Max(3)
        Integer vehicleType) {
}
