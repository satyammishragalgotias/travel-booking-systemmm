package com.wanderly.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class BookingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testCreateBooking_ValidationFailure_MissingFields() throws Exception {
        String invalidPayload = "{}";

        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Validation Failed")))
                .andExpect(jsonPath("$.details", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testCreateBooking_ValidationFailure_InvalidEmail() throws Exception {
        String invalidEmailPayload = "{\n" +
                "  \"packageId\": 1,\n" +
                "  \"customerName\": \"John Smith\",\n" +
                "  \"customerEmail\": \"not-a-valid-email\",\n" +
                "  \"customerPhone\": \"+91 9876543210\",\n" +
                "  \"travelDate\": \"2026-11-20\",\n" +
                "  \"travelersCount\": 2,\n" +
                "  \"paymentMethod\": \"Credit Card\"\n" +
                "}";

        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidEmailPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.details", hasItem(containsString("email"))));
    }

    @Test
    void testGetBookingByReference_Success() throws Exception {
        mockMvc.perform(get("/api/bookings/TEST-REF-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingReference", is("TEST-REF-001")))
                .andExpect(jsonPath("$.customerEmail", is("test@wanderly.com")))
                .andExpect(jsonPath("$.status", is("CONFIRMED")));
    }
}
