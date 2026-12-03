package uk.co.testdrivensolutions.parking.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record BillResponse(
        String vehicleReg,
        BigDecimal vehicleCharge,
        Instant timeIn,
        Instant timeOut) {
}
