package com.test.sla.infrastructure.loader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.sla.api.TicketMapper;
import com.test.sla.api.TicketRequest;
import com.test.sla.application.TicketService;
import com.test.sla.domain.model.Ticket;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

/**
 * Loads sample ticket data from a JSON file into the database on startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SampleDataLoader implements CommandLineRunner {

    private final TicketService ticketService;
    private final TicketMapper ticketMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {
        log.info("Loading sample tickets from JSON file...");

        try (InputStream inputStream = getClass().getResourceAsStream("/data/tickets.json")) {
            if (inputStream == null) {
                log.warn("Sample data file /data/tickets.json not found!");
                return;
            }

            List<TicketRequest> requests = objectMapper.readValue(inputStream, new TypeReference<List<TicketRequest>>() {});
            
            for (TicketRequest request : requests) {
                Ticket ticket = ticketMapper.toDomain(request);
                ticketService.createTicket(ticket);
            }

            log.info("Successfully loaded {} sample tickets.", requests.size());
        } catch (Exception e) {
            log.error("Failed to load sample tickets", e);
        }
    }
}
