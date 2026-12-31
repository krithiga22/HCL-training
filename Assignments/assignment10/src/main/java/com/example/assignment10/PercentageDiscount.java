package com.example.assignment10;

/**
 * Strategy 1: Calculates discount as a percentage of the total amount.
 */
public class PercentageDiscount implements DiscountStrategy {

    private final double percent;

    public PercentageDiscount(double percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percent must be between 0 and 100.");
        }
        this.percent = percent;
    }

    @Override
    public double calculateDiscount(double amount) {
        return amount * (percent / 100.0);
    }
}

