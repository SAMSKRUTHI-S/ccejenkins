package com.library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class FineCalculator {
    private static final double DAILY_FINE = 2.0;

    public double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null || returnDate == null) {
            throw new IllegalArgumentException("Dates are required");
        }
        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        return Math.max(0, overdueDays) * DAILY_FINE;
    }
}
