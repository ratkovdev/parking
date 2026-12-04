package uk.co.testdrivensolutions.parking.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import uk.co.testdrivensolutions.parking.repository.InMemoryParkingRepository;
import uk.co.testdrivensolutions.parking.repository.ParkingRepository;
import uk.co.testdrivensolutions.parking.service.PricingPolicy;
import uk.co.testdrivensolutions.parking.service.PricingPolicyImpl;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(ParkingProperties.class)
public class AppConfig {
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public PricingPolicy pricingPolicy() {
        return new PricingPolicyImpl();
    }

    @Bean
    public ParkingRepository parkingRepository(ParkingProperties properties) {
        return new InMemoryParkingRepository(properties.capacity());
    }
}
