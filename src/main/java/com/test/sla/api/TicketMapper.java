package com.test.sla.api;

import com.test.sla.domain.model.Ticket;
import com.test.sla.domain.model.TicketStatus;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class TicketMapper {

    public Ticket toDomain(TicketRequest request) {
        if (request == null) {
            return null;
        }

        OffsetDateTime createdAt = request.createdAt();
        if (createdAt == null) {
            createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        }

        return Ticket.builder()
                .createdAt(createdAt)
                .severity(request.severity())
                .customerTier(request.customerTier())
                .category(request.category())
                .summary(request.summary())
                .build();
    }

    public TicketResponse toResponse(Ticket ticket) {

        if (ticket == null) {
            return null;
        }

        TicketStatus status = TicketStatus.ACTIVE;
        if (ticket.getDueAt() != null && ticket.getDueAt().isBefore(OffsetDateTime.now())) {
            status = TicketStatus.OVERDUE;
        }

        return new TicketResponse(
                ticket.getId(),
                ticket.getCreatedAt(),
                ticket.getSeverity(),
                ticket.getCustomerTier(),
                ticket.getCategory(),
                ticket.getSummary(),
                ticket.getDueAt(),
                status
        );
    }
}
