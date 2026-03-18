package com.test.sla.application;

import com.test.sla.domain.model.Ticket;
import com.test.sla.domain.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service dedicated to retrieving the sorted ticket queue.
 */
@Service
@RequiredArgsConstructor
public class QueueService {

    private final TicketRepository ticketRepository;

    /**
     * Retrieves the SLA sorted queue based on pagination and default sort rules.
     */
    public List<Ticket> getSortedQueue(Pageable pageable) {
        return ticketRepository.findAll(pageable).getContent();
    }
}
