package org.cpts422.orbitbook.services;

import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;

@Service
public class PricingServiceImpl implements PricingService {

    public static final double PRICE_PER_KG = 10000.0;
    public static final double SIZE_SURCHARGE_RATE = 0.15;
    public static final double GTO_MULTIPLIER = 1.5;

    public static final int LOYALTY_MIN_LAUNCHES = 3;
    public static final double LOYALTY_DISCOUNT = 0.15;
    public static final double QUIZ_DISCOUNT = 0.05;
    public static final double FRIDAY_DISCOUNT = 0.02;

    @Override
    public double calculateBasePrice(double massKg) {
        if (massKg <= 0) {
            throw new IllegalArgumentException("Payload mass must be greater than 0 kg");
        }
        double roundedMass = Math.ceil(massKg);
        return roundedMass * PRICE_PER_KG;
    }

    @Override
    public double calculateSizeSurcharge(double basePrice, int sizeUnits) {
        if (sizeUnits < 1) {
            throw new IllegalArgumentException("Payload size must be at least 1U");
        }
        int extraUnits = sizeUnits - 1;
        return basePrice * SIZE_SURCHARGE_RATE * extraUnits;
    }

    @Override
    public double getOrbitMultiplier(String orbit) {
        if (orbit == null) {
            throw new IllegalArgumentException("Target orbit is required");
        }
        if (orbit.equalsIgnoreCase("LEO")) {
            return 1.0;
        } else if (orbit.equalsIgnoreCase("GTO")) {
            return GTO_MULTIPLIER;
        } else {
            throw new IllegalArgumentException("Unknown orbit: " + orbit);
        }
    }

    @Override
    public double applyDiscounts(double price, int completedLaunches, boolean quizDiscount, LocalDate bookingDate) {
        double discountedPrice = price;
        if (completedLaunches >= LOYALTY_MIN_LAUNCHES) {
            discountedPrice = discountedPrice * (1 - LOYALTY_DISCOUNT);
        }
        if (quizDiscount) {
            discountedPrice = discountedPrice * (1 - QUIZ_DISCOUNT);
        }
        if (bookingDate != null && bookingDate.getDayOfWeek() == DayOfWeek.FRIDAY) {
            discountedPrice = discountedPrice * (1 - FRIDAY_DISCOUNT);
        }
        return discountedPrice;
    }

    @Override
    public double calculateTotalPrice(double massKg, int sizeUnits, String orbit,
                                      int completedLaunches, boolean quizDiscount, LocalDate bookingDate) {
        double basePrice = calculateBasePrice(massKg);
        double priceBeforeOrbit = basePrice + calculateSizeSurcharge(basePrice, sizeUnits);
        double priceWithOrbit = priceBeforeOrbit * getOrbitMultiplier(orbit);
        double finalPrice = applyDiscounts(priceWithOrbit, completedLaunches, quizDiscount, bookingDate);
        return roundToCents(finalPrice);
    }

    private double roundToCents(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
