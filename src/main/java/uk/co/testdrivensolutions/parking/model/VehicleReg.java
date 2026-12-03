package uk.co.testdrivensolutions.parking.model;

import java.util.Locale;

public record VehicleReg(String regNumber) {
    public static VehicleReg fromString(String regNumber) {
        String value = regNumber.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        return new VehicleReg(value);
    }
}

