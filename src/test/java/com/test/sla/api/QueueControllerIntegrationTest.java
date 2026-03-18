package com.test.sla.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.sla.domain.model.Category;
import com.test.sla.domain.model.Tier;
import com.test.sla.domain.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class QueueControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TicketRepository ticketRepository;

    @BeforeEach
    void setUp() {
        ticketRepository.deleteAll();
    }

    @Test
    void queue_sorting_logic() throws Exception {
        OffsetDateTime baseTime = OffsetDateTime.of(2023, 10, 16, 9, 0, 0, 0, ZoneOffset.UTC);

        // Ticket 1: Enterprise Sev 5 (120 hours)
        createTicket(baseTime, 5, Tier.ENTERPRISE);
        
        // Ticket 2: Pro Sev 1 (8 hours) -> Should be due much earlier
        createTicket(baseTime, 1, Tier.PRO);

        // Ticket 3: Free Sev 1 (24 hours)
        createTicket(baseTime, 1, Tier.FREE);
        
        // Ticket 4: Enterprise Sev 1 (4 hours) -> Earliest due date
        createTicket(baseTime, 1, Tier.ENTERPRISE);

        // Fetch queue
        mockMvc.perform(get("/queue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                // First: Enterprise Sev 1 (4h)
                .andExpect(jsonPath("$[0].customerTier").value("ENTERPRISE"))
                .andExpect(jsonPath("$[0].severity").value(1))
                // Second: Pro Sev 1 (8h)
                .andExpect(jsonPath("$[1].customerTier").value("PRO"))
                .andExpect(jsonPath("$[1].severity").value(1))
                // Third: Free Sev 1 (24h)
                .andExpect(jsonPath("$[2].customerTier").value("FREE"))
                .andExpect(jsonPath("$[2].severity").value(1))
                // Fourth: Enterprise Sev 5 (120h)
                .andExpect(jsonPath("$[3].customerTier").value("ENTERPRISE"))
                .andExpect(jsonPath("$[3].severity").value(5));
    }
    
    @Test
    void queue_priority_sorting() throws Exception {
        // Two tickets with SAME DueAt (same creation time and same SLA hours: Enterprise Sev 3 = 24h, Free Sev 1 = 24h)
        OffsetDateTime baseTime = OffsetDateTime.of(2023, 10, 16, 9, 0, 0, 0, ZoneOffset.UTC);

        createTicket(baseTime, 1, Tier.FREE); // Sev 1 is higher priority than Sev 3
        createTicket(baseTime, 3, Tier.ENTERPRISE); 

        // Sev 1 should come before Sev 3
        mockMvc.perform(get("/queue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].severity").value(1))
                .andExpect(jsonPath("$[0].customerTier").value("FREE"))
                .andExpect(jsonPath("$[1].severity").value(3))
                .andExpect(jsonPath("$[1].customerTier").value("ENTERPRISE"));
    }

    private void createTicket(OffsetDateTime createdAt, int severity, Tier tier) throws Exception {
        TicketRequest request = new TicketRequest(
                createdAt,
                severity,
                tier,
                Category.OTHER,
                "Test ticket"
        );

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }
}
