package uk.co.testdrivensolutions.parking.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "parking")
public record ParkingProperties(
        @DefaultValue("100") @Min(1) int capacity,
        @DefaultValue("true") boolean threadSafe) {
}