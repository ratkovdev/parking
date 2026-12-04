package uk.co.testdrivensolutions.parking.model;

import java.util.Locale;
import java.util.Objects;

public record VehicleReg(String regNumber) {
    public static VehicleReg fromString(String regNumber) {
        Objects.requireNonNull(regNumber, "Car registration must not be null");
        String value = regNumber.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        return new VehicleReg(value);
    }
}

