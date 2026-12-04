package com.wanderly.controller;

import com.wanderly.dto.BookingRequest;
import com.wanderly.dto.BookingResponse;
import com.wanderly.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for managing tour package reservations, lookups, and cancellations.
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /** Creates a new confirmed booking and atomically reserves package slots. */
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        BookingResponse created = bookingService.createBooking(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /** Retrieves a single booking by its unique booking reference (e.g., WAN-XXXXXX). */
    @GetMapping("/{reference}")
    public ResponseEntity<BookingResponse> getBookingByReference(@PathVariable String reference) {
        return ResponseEntity.ok(bookingService.getBookingByReference(reference));
    }

    /** Lists bookings filtered by customer email, or all bookings when email is omitted. */
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getBookings(@RequestParam(required = false) String email) {
        if (email != null && !email.trim().isEmpty()) {
            return ResponseEntity.ok(bookingService.getBookingsByEmail(email));
        }
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    /** Cancels an existing booking and restores the reserved package slots. */
    @PostMapping("/{reference}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable String reference) {
        return ResponseEntity.ok(bookingService.cancelBooking(reference));
    }
}
