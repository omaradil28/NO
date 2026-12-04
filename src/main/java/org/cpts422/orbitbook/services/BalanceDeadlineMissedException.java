package org.cpts422.orbitbook.services;

import java.time.LocalDate;

public class BalanceDeadlineMissedException extends IllegalStateException {

    public BalanceDeadlineMissedException(LocalDate dueDate) {
        super("Balance was due " + dueDate + ". The booking was cancelled and the deposit is kept.");
    }
}
