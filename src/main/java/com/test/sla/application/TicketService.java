package com.test.sla.application;

import com.test.sla.domain.service.SLACalculator;
import com.test.sla.domain.service.SlaRules;
import com.test.sla.domain.model.Ticket;
import com.test.sla.domain.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Service that consolidates ticket-related operations.
 */
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final SLACalculator slaCalculator;
    private final SlaRules slaRules;

    /**
     * Creates a ticket and assigns its SLA due date.
     */
    public Ticket createTicket(Ticket newTicket) {
        newTicket.calculateSla(slaRules, slaCalculator);
        return ticketRepository.save(newTicket);
    }

    /**
     * Retrieves a single ticket by its ID.
     */
    public Optional<Ticket> getTicketById(UUID id) {
        return ticketRepository.findById(id);
    }
}
