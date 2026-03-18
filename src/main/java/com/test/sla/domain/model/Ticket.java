package com.test.sla.domain.model;

import com.test.sla.domain.service.SLACalculator;
import com.test.sla.domain.service.SlaRules;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Domain entity representing a support ticket, mapped to JPA.
 */
@Entity
@Table(name = "tickets")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {

    @Id
    private UUID id;
    private OffsetDateTime createdAt;
    private int severity;

    @Enumerated(EnumType.STRING)
    private Tier customerTier;

    @Enumerated(EnumType.STRING)
    private Category category;

    private String summary;
    
    // Computed property from the SLACalculator
    private OffsetDateTime dueAt;

    public Ticket(UUID id, OffsetDateTime createdAt, int severity, Tier customerTier, Category category, String summary, OffsetDateTime dueAt) {
        if (severity < 1 || severity > 5) {
            throw new IllegalArgumentException("Severity must be between 1 and 5");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("CreatedAt cannot be null");
        }
        if (summary == null || summary.length() > 200) {
            throw new IllegalArgumentException("Summary must not exceed 200 characters");
        }

        this.id = id != null ? id : UUID.randomUUID();
        this.createdAt = createdAt;
        this.severity = severity;
        this.customerTier = customerTier;
        this.category = category;
        this.summary = summary;
        this.dueAt = dueAt;
    }
    
    /**
     * Set the SLA due time computed by a domain service.
     */
    public void setDueAt(OffsetDateTime dueAt) {
        this.dueAt = dueAt;
    }

    /**
     * Calculates and assigns the SLA due date based on domain rules and calculator.
     */
    public void calculateSla(SlaRules slaRules, SLACalculator slaCalculator) {
        Duration duration = slaRules.getSlaDuration(this.severity, this.customerTier);
        this.dueAt = slaCalculator.calculateDueTime(this.createdAt, duration);
    }
}
