package org.cpts422.orbitbook.services;

import java.time.LocalDate;

/**
 * Thrown when the balance is paid after its due date; the booking is cancelled and the deposit kept.
 */
public class BalanceDeadlineMissedException extends IllegalStateException {

    public BalanceDeadlineMissedException(LocalDate dueDate) {
        super("Balance was due " + dueDate + ". The booking was cancelled and the deposit is kept.");
    }
}
