package uk.co.testdrivensolutions.parking.api.dto;

import uk.co.testdrivensolutions.parking.model.Bill;

import java.math.BigDecimal;
import java.time.Instant;

public record BillResponse(
        String vehicleReg,
        BigDecimal vehicleCharge,
        Instant timeIn,
        Instant timeOut) {
    public static BillResponse convert(Bill bill) {
        return new BillResponse(
                bill.vehicleReg().regNumber(),
                bill.charge(),
                bill.timeIn(),
                bill.timeOut());
    }
}
