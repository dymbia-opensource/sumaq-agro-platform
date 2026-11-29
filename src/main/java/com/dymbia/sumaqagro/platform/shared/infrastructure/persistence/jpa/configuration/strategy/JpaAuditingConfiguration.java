package com.dymbia.sumaqagro.platform.shared.infrastructure.persistence.jpa.configuration.strategy;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration that enables JPA auditing for the creation and update timestamps.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfiguration {

}
