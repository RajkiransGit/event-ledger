package com.eventledger;

import com.eventledger.model.Event;
import com.eventledger.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository repository;

    @BeforeEach
    void setup() {
        repository.deleteAll();
    }

    // 1. Idempotency
    @Test
    void testDuplicateEventSubmission() throws Exception {
        String payload = """
            {
              "eventId": "evt-001",
              "accountId": "acct-123",
              "type": "CREDIT",
              "amount": 100.0,
              "currency": "USD",
              "eventTimestamp": "2026-05-15T14:02:11Z"
            }
            """;

        // First submission
        mockMvc.perform(post("/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value("evt-001"));

        // Duplicate submission
        mockMvc.perform(post("/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value("evt-001"));

        // Ensure only one record exists
        assert(repository.count() == 1);
    }

    // 2. Out-of-Order Tolerance
    @Test
    void testOutOfOrderEventsListing() throws Exception {
        String event1 = """
            {
              "eventId": "evt-002",
              "accountId": "acct-123",
              "type": "CREDIT",
              "amount": 200.0,
              "currency": "USD",
              "eventTimestamp": "2026-05-16T14:02:11Z"
            }
            """;

        String event2 = """
            {
              "eventId": "evt-003",
              "accountId": "acct-123",
              "type": "DEBIT",
              "amount": 50.0,
              "currency": "USD",
              "eventTimestamp": "2026-05-15T14:02:11Z"
            }
            """;

        // Submit later event first
        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content(event1))
                .andExpect(status().isOk());

        // Submit earlier event second
        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content(event2))
                .andExpect(status().isOk());

        // Verify chronological order
        mockMvc.perform(get("/events?account=acct-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventId").value("evt-003"))
                .andExpect(jsonPath("$[1].eventId").value("evt-002"));
    }

    // 3. Balance Computation
    @Test
    void testBalanceComputation() throws Exception {
        String credit = """
            {
              "eventId": "evt-004",
              "accountId": "acct-999",
              "type": "CREDIT",
              "amount": 300.0,
              "currency": "USD",
              "eventTimestamp": "2026-05-15T14:02:11Z"
            }
            """;

        String debit = """
            {
              "eventId": "evt-005",
              "accountId": "acct-999",
              "type": "DEBIT",
              "amount": 100.0,
              "currency": "USD",
              "eventTimestamp": "2026-05-16T14:02:11Z"
            }
            """;

        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content(credit))
                .andExpect(status().isOk());

        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content(debit))
                .andExpect(status().isOk());

        mockMvc.perform(get("/accounts/acct-999/balance"))
                .andExpect(status().isOk())
                .andExpect(content().string("200.0"));
    }

    // 4. Validation
    @Test
    void testInvalidEventSubmission() throws Exception {
        String invalidPayload = """
            {
              "eventId": "evt-006",
              "accountId": "acct-123",
              "type": "INVALID_TYPE",
              "amount": -50.0,
              "currency": "USD",
              "eventTimestamp": "2026-05-15T14:02:11Z"
            }
            """;

        mockMvc.perform(post("/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
    }
}
