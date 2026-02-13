package com.epam.infrastructure.health;

import com.netflix.eureka.EurekaServerContext;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EurekaRegistryHealthIndicator implements HealthIndicator {

    private final EurekaServerContext serverContext;

    @Override
    public Health health() {
        try {
            int apps = serverContext.getRegistry()
                    .getApplications()
                    .getRegisteredApplications()
                    .size();

            int instances = serverContext.getRegistry()
                    .getApplications()
                    .getRegisteredApplications()
                    .stream()
                    .mapToInt(a -> a.getInstances().size())
                    .sum();

            return Health.up()
                    .withDetail("eureka", "running")
                    .withDetail("registeredApplications", apps)
                    .withDetail("registeredInstances", instances)
                    .build();
        } catch (Exception ex) {
            return Health.down()
                    .withDetail("eureka", "unavailable")
                    .withException(ex)
                    .build();
        }
    }
}