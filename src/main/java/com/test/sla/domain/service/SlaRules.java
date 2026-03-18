package com.test.sla.domain.service;

import com.test.sla.domain.model.Tier;

import java.time.Duration;

/**
 * Interface for business rules determining SLA duration based on ticket attributes.
 */
public interface SlaRules {
    /**
     * @param severity Ticket severity (1-5)
     * @param tier Customer tier
     * @return Duration allowed for the SLA
     */
    Duration getSlaDuration(int severity, Tier tier);
}
