package com.wanderly.service;

import com.wanderly.dto.BookingRequest;
import com.wanderly.dto.BookingResponse;
import com.wanderly.exception.BadRequestException;
import com.wanderly.exception.ResourceNotFoundException;
import com.wanderly.model.Booking;
import com.wanderly.model.TourPackage;
import com.wanderly.repository.BookingRepository;
import com.wanderly.repository.PackageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for booking lifecycle management, including transactional slot reservation,
 * reference generation, lookup, and cancellation with slot restoration.
 */
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PackageRepository packageRepository;
    private final SecureRandom random = new SecureRandom();

    public BookingService(BookingRepository bookingRepository, PackageRepository packageRepository) {
        this.bookingRepository = bookingRepository;
        this.packageRepository = packageRepository;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest req) {
        TourPackage tourPackage = packageRepository.findById(req.getPackageId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected tour package does not exist (ID: " + req.getPackageId() + ")"));

        if (tourPackage.getAvailableSlots() < req.getTravelersCount()) {
            throw new BadRequestException("Not enough available slots for this package. Available slots: " + tourPackage.getAvailableSlots());
        }

        // Atomically decrement slots
        boolean decremented = packageRepository.decrementSlots(tourPackage.getId(), req.getTravelersCount());
        if (!decremented) {
            throw new BadRequestException("Failed to reserve slots due to high demand. Please try again.");
        }

        BigDecimal totalPrice = tourPackage.getPrice().multiply(BigDecimal.valueOf(req.getTravelersCount()));

        Booking b = new Booking();
        b.setBookingReference(generateReference());
        b.setPackageId(tourPackage.getId());
        b.setCustomerName(req.getCustomerName().trim());
        b.setCustomerEmail(req.getCustomerEmail().trim().toLowerCase());
        b.setCustomerPhone(req.getCustomerPhone().trim());
        b.setTravelDate(req.getTravelDate());
        b.setTravelersCount(req.getTravelersCount());
        b.setTotalPrice(totalPrice);
        b.setPaymentMethod(req.getPaymentMethod());
        b.setPaymentStatus("PAID");
        b.setStatus("CONFIRMED");
        b.setSpecialRequests(req.getSpecialRequests() != null ? req.getSpecialRequests().trim() : null);

        Booking saved = bookingRepository.insert(b);
        saved.setPackageTitle(tourPackage.getTitle());
        saved.setPackageLocation(tourPackage.getLocation());

        return BookingResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingByReference(String reference) {
        Booking b = bookingRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("No booking found with reference: " + reference));
        return BookingResponse.fromEntity(b);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByEmail(String email) {
        return bookingRepository.findByEmail(email.trim().toLowerCase()).stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookingResponse cancelBooking(String reference) {
        Booking b = bookingRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("No booking found with reference: " + reference));

        if ("CANCELLED".equalsIgnoreCase(b.getStatus())) {
            throw new BadRequestException("Booking " + reference + " is already cancelled.");
        }

        bookingRepository.updateStatus(reference, "CANCELLED");
        packageRepository.incrementSlots(b.getPackageId(), b.getTravelersCount());

        b.setStatus("CANCELLED");
        return BookingResponse.fromEntity(b);
    }

    private String generateReference() {
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder("WAN-");
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
