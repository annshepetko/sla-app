package com.test.sla.domain.service;

import java.time.Duration;
import java.time.OffsetDateTime;

/**
 * Strategy interface to calculate due dates.
 */
public interface SLACalculator {
    /**
     * Calculates the due date for a given ticket.
     * @param createdAt Creation time of the ticket
     * @param slaDuration Total business time allowed for the SLA
     * @return The exact DueAt timestamp
     */
    OffsetDateTime calculateDueTime(OffsetDateTime createdAt, Duration slaDuration);
}
