package com.wanderly.service;

import com.wanderly.dto.BookingRequest;
import com.wanderly.dto.BookingResponse;
import com.wanderly.exception.BadRequestException;
import com.wanderly.exception.ResourceNotFoundException;
import com.wanderly.model.Booking;
import com.wanderly.model.TourPackage;
import com.wanderly.repository.BookingRepository;
import com.wanderly.repository.PackageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private PackageRepository packageRepository;

    @InjectMocks
    private BookingService bookingService;

    private TourPackage mockPackage;

    @BeforeEach
    void setUp() {
        mockPackage = new TourPackage();
        mockPackage.setId(1L);
        mockPackage.setTitle("Tropical Bali Escape");
        mockPackage.setLocation("Bali, Indonesia");
        mockPackage.setDays("5 days / 4 nights");
        mockPackage.setPrice(new BigDecimal("25000.00"));
        mockPackage.setAvailableSlots(10);
    }

    @Test
    void testCreateBooking_Success() {
        BookingRequest request = new BookingRequest(
                1L, "Jane Doe", "jane@example.com", "+91 9876543210",
                LocalDate.now().plusDays(10), 2, "Credit Card", "Quiet room"
        );

        when(packageRepository.findById(1L)).thenReturn(Optional.of(mockPackage));
        when(packageRepository.decrementSlots(1L, 2)).thenReturn(true);
        when(bookingRepository.insert(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setId(100L);
            return b;
        });

        BookingResponse response = bookingService.createBooking(request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Jane Doe", response.getCustomerName());
        assertEquals("jane@example.com", response.getCustomerEmail());
        assertEquals(2, response.getTravelersCount());
        assertEquals(new BigDecimal("50000.00"), response.getTotalPrice());
        assertEquals("CONFIRMED", response.getStatus());
        assertTrue(response.getBookingReference().startsWith("WAN-"));

        verify(packageRepository, times(1)).decrementSlots(1L, 2);
        verify(bookingRepository, times(1)).insert(any(Booking.class));
    }

    @Test
    void testCreateBooking_PackageNotFound() {
        BookingRequest request = new BookingRequest(
                999L, "Jane Doe", "jane@example.com", "+91 9876543210",
                LocalDate.now().plusDays(10), 2, "Credit Card", null
        );

        when(packageRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookingService.createBooking(request));
        verify(bookingRepository, never()).insert(any());
    }

    @Test
    void testCreateBooking_NotEnoughSlots() {
        mockPackage.setAvailableSlots(1);
        BookingRequest request = new BookingRequest(
                1L, "Jane Doe", "jane@example.com", "+91 9876543210",
                LocalDate.now().plusDays(10), 4, "Credit Card", null
        );

        when(packageRepository.findById(1L)).thenReturn(Optional.of(mockPackage));

        assertThrows(BadRequestException.class, () -> bookingService.createBooking(request));
        verify(packageRepository, never()).decrementSlots(anyLong(), anyInt());
        verify(bookingRepository, never()).insert(any());
    }

    @Test
    void testCancelBooking_Success() {
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setBookingReference("WAN-ABC123");
        booking.setPackageId(1L);
        booking.setTravelersCount(2);
        booking.setStatus("CONFIRMED");

        when(bookingRepository.findByReference("WAN-ABC123")).thenReturn(Optional.of(booking));
        when(bookingRepository.updateStatus("WAN-ABC123", "CANCELLED")).thenReturn(true);

        BookingResponse response = bookingService.cancelBooking("WAN-ABC123");

        assertEquals("CANCELLED", response.getStatus());
        verify(bookingRepository, times(1)).updateStatus("WAN-ABC123", "CANCELLED");
        verify(packageRepository, times(1)).incrementSlots(1L, 2);
    }
}
