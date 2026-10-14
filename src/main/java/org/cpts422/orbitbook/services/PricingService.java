package org.cpts422.orbitbook.services;

import java.time.LocalDate;

public interface PricingService {

    // BR1: $10,000 per kg, mass rounded up to the nearest whole kg
    double calculateBasePrice(double massKg);

    // BR4: each 1U past the first adds 15% of the base price
    double calculateSizeSurcharge(double basePrice, int sizeUnits);

    // BR5: GTO costs 1.5x compared to LEO
    double getOrbitMultiplier(String orbit);

    // BR7, BR9, BR10: loyalty, quiz and Friday discounts
    double applyDiscounts(double price, int completedLaunches, boolean quizDiscount, LocalDate bookingDate);

    double calculateTotalPrice(double massKg, int sizeUnits, String orbit,
                               int completedLaunches, boolean quizDiscount, LocalDate bookingDate);
}
