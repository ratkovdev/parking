package uk.co.testdrivensolutions.parking.model;

import java.math.BigDecimal;
import java.util.Arrays;

public enum VehicleType {
    SMALL(1, new BigDecimal("0.10")),
    MEDIUM(2, new BigDecimal("0.20")),
    LARGE(3, new BigDecimal("0.40"));

    private final int code;
    private final BigDecimal ratePerMinute;

    VehicleType(int code, BigDecimal ratePerMinute) {
        this.code = code;
        this.ratePerMinute = ratePerMinute;
    }

    public int code() {
        return code;
    }

    public BigDecimal ratePerMinute() {
        return ratePerMinute;
    }

    public static VehicleType fromCode(int code) {
        return Arrays.stream(values())
                .filter(type -> type.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown vehicle type: " + code + " (expected 1, 2 or 3)"));
    }
}
