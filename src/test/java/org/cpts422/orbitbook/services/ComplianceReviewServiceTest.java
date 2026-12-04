package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.ComplianceStatus;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** UC-15 Review Compliance Booking. */
@ExtendWith(MockitoExtension.class)
class ComplianceReviewServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private ComplianceReviewService service;

    private Booking booking(ComplianceStatus status, LocalDateTime deadline) {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setComplianceStatus(status);
        booking.setComplianceReviewDeadline(deadline);
        booking.setAmountPaid(250.0);
        booking.setStatus("PENDING");
        return booking;
    }

    // ---------- findPendingReviews ----------

    @Test
    @DisplayName("UC-15-TC-01: findPendingReviews returns the repository's PENDING bookings")
    void findPendingReviewsReturnsPending() {
        List<Booking> pending = List.of(booking(ComplianceStatus.PENDING, null));
        when(bookingRepository.findByComplianceStatus(ComplianceStatus.PENDING)).thenReturn(pending);

        assertSame(pending, service.findPendingReviews());
    }

    // ---------- approve ----------

    @Test
    @DisplayName("UC-15-TC-02: approve with a future deadline sets APPROVED and clears the deadline")
    void approveFutureDeadline() {
        Booking b = booking(ComplianceStatus.PENDING, LocalDateTime.now().plusDays(1));
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(b));
        when(bookingRepository.save(b)).thenReturn(b);

        Booking result = service.approve(1L);

        assertEquals(ComplianceStatus.APPROVED, result.getComplianceStatus());
        assertNull(result.getComplianceReviewDeadline());
        assertEquals("PENDING", result.getStatus());
    }

    @Test
    @DisplayName("UC-15-TC-03: approve with no deadline set sets APPROVED")
    void approveNoDeadline() {
        Booking b = booking(ComplianceStatus.PENDING, null);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(b));
        when(bookingRepository.save(b)).thenReturn(b);

        assertEquals(ComplianceStatus.APPROVED, service.approve(1L).getComplianceStatus());
    }

    @Test
    @DisplayName("UC-15-TC-04: approve after the deadline auto-releases, refunds, and throws")
    void approveExpiredDeadline() {
        Booking b = booking(ComplianceStatus.PENDING, LocalDateTime.now().minusMinutes(1));
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(b));

        ComplianceReviewExpiredException e = assertThrows(ComplianceReviewExpiredException.class,
                () -> service.approve(1L));

        assertEquals("The compliance review deadline has passed; the booking was released", e.getMessage());
        assertInstanceOf(IllegalStateException.class, e);
        assertEquals(ComplianceStatus.AUTO_RELEASED, b.getComplianceStatus());
        assertEquals("CANCELLED", b.getStatus());
        assertEquals(250.0, b.getRefundAmount());
        assertNull(b.getComplianceReviewDeadline());
        verify(bookingRepository).save(b);
    }

    @Test
    @DisplayName("UC-15-TC-05: approve an unknown booking id throws IllegalArgumentException")
    void approveNotFound() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        BookingNotFoundException e = assertThrows(BookingNotFoundException.class, () -> service.approve(99L));

        assertEquals("Booking not found", e.getMessage());
        assertInstanceOf(IllegalArgumentException.class, e);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-15-TC-06: approve a booking that is not PENDING throws IllegalStateException")
    void approveNotPending() {
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking(ComplianceStatus.APPROVED, null)));

        ComplianceReviewNotPendingException e = assertThrows(ComplianceReviewNotPendingException.class,
                () -> service.approve(1L));

        assertEquals("This booking does not have a pending compliance review", e.getMessage());
        assertInstanceOf(IllegalStateException.class, e);
        verify(bookingRepository, never()).save(any());
    }

    // ---------- reject ----------

    @Test
    @DisplayName("UC-15-TC-07: reject a pending booking sets REJECTED, cancels, and refunds amount paid")
    void rejectPending() {
        Booking b = booking(ComplianceStatus.PENDING, LocalDateTime.now().plusHours(2));
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(b));
        when(bookingRepository.save(b)).thenReturn(b);

        Booking result = service.reject(1L);

        assertEquals(ComplianceStatus.REJECTED, result.getComplianceStatus());
        assertEquals("CANCELLED", result.getStatus());
        assertEquals(250.0, result.getRefundAmount());
        assertNull(result.getComplianceReviewDeadline());
    }

    @Test
    @DisplayName("UC-15-TC-08: reject after the deadline auto-releases and throws")
    void rejectExpired() {
        Booking b = booking(ComplianceStatus.PENDING, LocalDateTime.now().minusSeconds(5));
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(b));

        ComplianceReviewExpiredException e = assertThrows(ComplianceReviewExpiredException.class,
                () -> service.reject(1L));

        assertEquals("The compliance review deadline has passed; the booking was released", e.getMessage());
        assertEquals(ComplianceStatus.AUTO_RELEASED, b.getComplianceStatus());
        verify(bookingRepository).save(b);
    }

    @Test
    @DisplayName("UC-15-TC-09: reject an unknown booking id throws IllegalArgumentException")
    void rejectNotFound() {
        when(bookingRepository.findById(5L)).thenReturn(Optional.empty());

        BookingNotFoundException e = assertThrows(BookingNotFoundException.class, () -> service.reject(5L));

        assertEquals("Booking not found", e.getMessage());
    }

    @Test
    @DisplayName("UC-15-TC-10: reject a booking that is not PENDING throws IllegalStateException")
    void rejectNotPending() {
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking(ComplianceStatus.NOT_REQUIRED, null)));

        ComplianceReviewNotPendingException e = assertThrows(ComplianceReviewNotPendingException.class,
                () -> service.reject(1L));

        assertEquals("This booking does not have a pending compliance review", e.getMessage());
    }

    // ---------- releaseExpiredReviews ----------

    @Test
    @DisplayName("UC-15-TC-11: releaseExpiredReviews releases each expired booking and returns the count")
    void releaseExpiredReleasesAll() {
        LocalDateTime now = LocalDateTime.now();
        Booking a = booking(ComplianceStatus.PENDING, now.minusHours(1));
        Booking b = booking(ComplianceStatus.PENDING, now.minusHours(2));
        when(bookingRepository.findByComplianceStatusAndComplianceReviewDeadlineLessThanEqual(
                ComplianceStatus.PENDING, now)).thenReturn(List.of(a, b));

        assertEquals(2, service.releaseExpiredReviews(now));

        assertEquals(ComplianceStatus.AUTO_RELEASED, a.getComplianceStatus());
        assertEquals(ComplianceStatus.AUTO_RELEASED, b.getComplianceStatus());
        verify(bookingRepository).save(a);
        verify(bookingRepository).save(b);
    }

    @Test
    @DisplayName("UC-15-TC-12: releaseExpiredReviews with nothing expired returns 0 and saves nothing")
    void releaseExpiredNone() {
        LocalDateTime now = LocalDateTime.now();
        when(bookingRepository.findByComplianceStatusAndComplianceReviewDeadlineLessThanEqual(
                ComplianceStatus.PENDING, now)).thenReturn(Collections.emptyList());

        assertEquals(0, service.releaseExpiredReviews(now));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("UC-15-TC-13: releaseExpiredReviews throws when the query contains a null booking")
    void releaseExpiredNullElement() {
        LocalDateTime now = LocalDateTime.now();
        when(bookingRepository.findByComplianceStatusAndComplianceReviewDeadlineLessThanEqual(
                ComplianceStatus.PENDING, now)).thenReturn(Arrays.asList((Booking) null));

        InvalidBookingRecordException e = assertThrows(InvalidBookingRecordException.class,
                () -> service.releaseExpiredReviews(now));

        assertEquals("Compliance review query returned an empty booking record", e.getMessage());
        assertInstanceOf(IllegalStateException.class, e);
    }
}
