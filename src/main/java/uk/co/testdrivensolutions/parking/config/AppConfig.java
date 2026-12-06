package uk.co.testdrivensolutions.parking.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import uk.co.testdrivensolutions.parking.repository.InMemoryParkingRepository;
import uk.co.testdrivensolutions.parking.repository.ParkingRepository;
import uk.co.testdrivensolutions.parking.repository.SynchronizedParkingRepository;
import uk.co.testdrivensolutions.parking.service.PricingPolicy;
import uk.co.testdrivensolutions.parking.service.PricingPolicyImpl;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(ParkingProperties.class)
public class AppConfig {

    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);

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
        var repository = new InMemoryParkingRepository(properties.capacity());
        if (!properties.threadSafe()) {
            log.info("Parking repository: in-memory, NOT THREAD-SAFE, capacity {}", properties.capacity());
            return repository;
        }
        log.info("Parking repository: in-memory, THREAD-SAFE, capacity {}", properties.capacity());
        return new SynchronizedParkingRepository(repository);
    }
}
