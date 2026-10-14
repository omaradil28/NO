package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;

import java.time.LocalDate;

public interface BookingService {

    Iterable<Booking> findAll();

    Iterable<Booking> findByCustomer(String customerName);

    double getQuote(String customerName, double massKg, int sizeUnits,
                    String orbit, boolean quizDiscount, LocalDate today);

    Booking createBooking(String customerName, Long launchId, double massKg, int sizeUnits,
                          String orbit, boolean quizDiscount, boolean insured,
                          boolean exportControlled, boolean hazardousMaterial, LocalDate today);

    Booking payBalance(Long bookingId, LocalDate today);

    Booking cancelBooking(Long bookingId, LocalDate today);

    Booking rebook(Long bookingId, Long newLaunchId, LocalDate today);
}
