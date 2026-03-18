package com.test.sla.application;

import com.test.sla.domain.model.Ticket;
import com.test.sla.domain.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QueueServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private QueueService queueService;

    @Test
    void getSortedQueue_returnsContentFromRepository() {
        // Given
        Pageable pageable = PageRequest.of(0, 50);
        Ticket ticket = Ticket.builder()
                .summary("Test")
                .severity(1)
                .createdAt(OffsetDateTime.now())
                .build();
        Page<Ticket> page = new PageImpl<>(List.of(ticket));
        
        when(ticketRepository.findAll(pageable)).thenReturn(page);

        // When
        List<Ticket> result = queueService.getSortedQueue(pageable);

        // Then
        assertThat(result).hasSize(1).contains(ticket);
    }
}
