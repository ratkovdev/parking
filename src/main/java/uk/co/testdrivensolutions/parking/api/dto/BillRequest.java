package uk.co.testdrivensolutions.parking.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import uk.co.testdrivensolutions.parking.api.validation.VehicleRegistrationValidation;

public record BillRequest(
        @Schema(description = "Reg number of the parked vehicle", example = "AA12BBB")
        @VehicleRegistrationValidation
        String vehicleReg) {
}
