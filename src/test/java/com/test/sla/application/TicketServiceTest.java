package com.test.sla.application;

import com.test.sla.domain.service.SLACalculator;
import com.test.sla.domain.service.SlaRules;
import com.test.sla.domain.model.Ticket;
import com.test.sla.domain.repository.TicketRepository;
import com.test.sla.domain.model.Tier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private SLACalculator slaCalculator;

    @Mock
    private SlaRules slaRules;

    @InjectMocks
    private TicketService ticketService;

    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticket = Ticket.builder()
                .severity(1)
                .customerTier(Tier.ENTERPRISE)
                .createdAt(OffsetDateTime.now())
                .summary("Test Summary")
                .build();
    }

    @Test
    void createTicket_calculatesSlaAndSaves() {
        // Given
        Duration slaDuration = Duration.ofHours(4);
        OffsetDateTime calculatedDueAt = ticket.getCreatedAt().plus(slaDuration);
        
        when(slaRules.getSlaDuration(ticket.getSeverity(), ticket.getCustomerTier())).thenReturn(slaDuration);
        when(slaCalculator.calculateDueTime(ticket.getCreatedAt(), slaDuration)).thenReturn(calculatedDueAt);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Ticket createdTicket = ticketService.createTicket(ticket);

        // Then
        assertThat(createdTicket.getDueAt()).isEqualTo(calculatedDueAt);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void getTicketById_returnsTicketIfFound() {
        // Given
        UUID id = UUID.randomUUID();
        when(ticketRepository.findById(id)).thenReturn(Optional.of(ticket));

        // When
        Optional<Ticket> result = ticketService.getTicketById(id);

        // Then
        assertThat(result).isPresent().contains(ticket);
    }
}
