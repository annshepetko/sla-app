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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TicketControllerIntegrationTest {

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
    void create_valid_ticket_returns_created_ticket_with_active_status() throws Exception {
        // Use current date to ensure it's ACTIVE
        OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        
        TicketRequest request = new TicketRequest(
                createdAt,
                1,
                Tier.ENTERPRISE,
                Category.PAYMENTS,
                "Urgent payment issue"
        );

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.dueAt").isNotEmpty())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.severity").value(1))
                .andExpect(jsonPath("$.customerTier").value("ENTERPRISE"));
    }

    @Test
    void create_ticket_with_past_date_returns_overdue_status() throws Exception {
        // Use a date far in the past
        OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC).minusDays(10);
        
        TicketRequest request = new TicketRequest(
                createdAt,
                1,
                Tier.ENTERPRISE,
                Category.PAYMENTS,
                "Old issue"
        );

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OVERDUE"));
    }

    @Test
    void create_invalid_ticket_returns_400() throws Exception {
        OffsetDateTime createdAt = OffsetDateTime.of(2023, 10, 16, 9, 0, 0, 0, ZoneOffset.UTC);
        
        TicketRequest request = new TicketRequest(
                createdAt,
                6, // Invalid severity
                Tier.ENTERPRISE,
                Category.PAYMENTS,
                "Urgent payment issue"
        );

        mockMvc.perform(post("/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.severity").exists());
    }
}
