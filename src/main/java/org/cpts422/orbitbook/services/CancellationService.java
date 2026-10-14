package org.cpts422.orbitbook.services;

public interface CancellationService {

    // BR3: fee rate depends on how many days before launch the booking is cancelled
    double getCancellationFeeRate(long daysBeforeLaunch);

    // BR2 + BR3 + BR6: how much of what the customer paid comes back to them
    double calculateRefund(double totalPrice, double amountPaid, long daysBeforeLaunch, int launchDelayDays);
}
