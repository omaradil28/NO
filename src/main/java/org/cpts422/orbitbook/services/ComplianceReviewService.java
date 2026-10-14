package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.ComplianceStatus;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComplianceReviewService {

    private final BookingRepository bookingRepository;

    public ComplianceReviewService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public List<Booking> findPendingReviews() {
        return bookingRepository.findByComplianceStatus(ComplianceStatus.PENDING);
    }

    public Booking approve(@NonNull Long bookingId) {
        Booking booking = findPendingBooking(bookingId);
        releaseIfExpired(booking, LocalDateTime.now());
        if (booking.getComplianceStatus() != ComplianceStatus.PENDING) {
            throw new IllegalStateException("The compliance review deadline has passed; the booking was released");
        }
        booking.setComplianceStatus(ComplianceStatus.APPROVED);
        booking.setComplianceReviewDeadline(null);
        return bookingRepository.save(booking);
    }

    public Booking reject(@NonNull Long bookingId) {
        Booking booking = findPendingBooking(bookingId);
        releaseIfExpired(booking, LocalDateTime.now());
        if (booking.getComplianceStatus() != ComplianceStatus.PENDING) {
            throw new IllegalStateException("The compliance review deadline has passed; the booking was released");
        }
        releaseBooking(booking, ComplianceStatus.REJECTED);
        return bookingRepository.save(booking);
    }

    public int releaseExpiredReviews(LocalDateTime now) {
        List<Booking> expired = bookingRepository
                .findByComplianceStatusAndComplianceReviewDeadlineLessThanEqual(
                        ComplianceStatus.PENDING, now);
        for (Booking booking : expired) {
            if (booking == null) {
                throw new IllegalStateException("Compliance review query returned an empty booking record");
            }
            releaseBooking(booking, ComplianceStatus.AUTO_RELEASED);
            bookingRepository.save(booking);
        }
        return expired.size();
    }

    private void releaseIfExpired(Booking booking, LocalDateTime now) {
        if (booking.getComplianceReviewDeadline() != null
                && !booking.getComplianceReviewDeadline().isAfter(now)) {
            releaseBooking(booking, ComplianceStatus.AUTO_RELEASED);
            bookingRepository.save(booking);
        }
    }

    private void releaseBooking(Booking booking, ComplianceStatus complianceStatus) {
        booking.setComplianceStatus(complianceStatus);
        booking.setComplianceReviewDeadline(null);
        booking.setRefundAmount(booking.getAmountPaid());
        booking.setStatus("CANCELLED");
    }

    @NonNull
    private Booking findPendingBooking(@NonNull Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (booking.getComplianceStatus() != ComplianceStatus.PENDING) {
            throw new IllegalStateException("This booking does not have a pending compliance review");
        }
        return booking;
    }
}
