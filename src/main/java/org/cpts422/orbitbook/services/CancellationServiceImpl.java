package org.cpts422.orbitbook.services;

import org.springframework.stereotype.Service;

@Service
public class CancellationServiceImpl implements CancellationService {

    public static final double DEPOSIT_RATE = 0.20;
    public static final int FREE_CANCEL_DELAY_DAYS = 14;

    @Override
    public double getCancellationFeeRate(long daysBeforeLaunch) {
        if (daysBeforeLaunch < 0) {
            throw new IllegalArgumentException("Cannot cancel a booking after the launch date");
        }
        if (daysBeforeLaunch >= 180) {
            return 0.10;
        } else if (daysBeforeLaunch >= 90) {
            return 0.30;
        } else if (daysBeforeLaunch >= 30) {
            return 0.60;
        } else {
            return 0.90;
        }
    }

    @Override
    public double calculateRefund(double totalPrice, double amountPaid, long daysBeforeLaunch, int launchDelayDays) {
        // BR6: a delay of more than 14 days means everything paid comes back
        if (launchDelayDays > FREE_CANCEL_DELAY_DAYS) {
            return amountPaid;
        }
        double cancellationFee = amountPaid * getCancellationFeeRate(daysBeforeLaunch);
        // BR2: the 20% deposit is never refunded, so we always keep at least that much
        double deposit = totalPrice * DEPOSIT_RATE;
        double amountKept = Math.max(cancellationFee, deposit);
        double refund = amountPaid - amountKept;
        if (refund < 0) {
            refund = 0;
        }
        return Math.round(refund * 100) / 100.0;
    }
}
