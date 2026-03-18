package com.test.sla.api;

import com.test.sla.domain.model.Category;
import com.test.sla.domain.model.Tier;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

/**
 * Incoming request DTO for creating a new Ticket.
 */
public record TicketRequest(
        OffsetDateTime createdAt,

        @Min(value = 1, message = "severity must be between 1 and 5")
        @Max(value = 5, message = "severity must be between 1 and 5")
        int severity,

        @NotNull(message = "customerTier is required")
        Tier customerTier,

        @NotNull(message = "category is required")
        Category category,

        @NotNull(message = "summary is required")
        @Size(max = 200, message = "summary must not exceed 200 characters")
        String summary
) {}
