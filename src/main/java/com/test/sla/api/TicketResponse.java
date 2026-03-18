package com.test.sla.api;

import com.test.sla.domain.model.Category;
import com.test.sla.domain.model.Tier;
import com.test.sla.domain.model.Ticket;
import com.test.sla.domain.model.TicketStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Outgoing response DTO for a Ticket.
 */
public record TicketResponse(
        UUID id,
        OffsetDateTime createdAt,
        int severity,
        Tier customerTier,
        Category category,
        String summary,
        OffsetDateTime dueAt,
        TicketStatus status
) {
}
