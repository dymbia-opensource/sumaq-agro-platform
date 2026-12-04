package com.dymbia.sumaqagro.platform.shared.infrastructure.time.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Clock configuration.
 * <p>
 * Publishes the UTC system clock as a bean, so application services receive it through their
 * constructor and tests can pass a fixed clock instead.
 * </p>
 */
@Configuration
public class ClockConfiguration {

    /**
     * Creates the clock used by the application services.
     *
     * @return the UTC system clock
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
