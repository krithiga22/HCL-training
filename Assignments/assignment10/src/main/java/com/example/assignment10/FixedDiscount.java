package com.example.assignment10;

/**
 * Strategy 2: Calculates a fixed flat discount (capped so final price never goes negative).
 */
public class FixedDiscount implements DiscountStrategy {

    private final double fixedAmount;

    public FixedDiscount(double fixedAmount) {
        if (fixedAmount < 0) {
            throw new IllegalArgumentException("Fixed discount cannot be negative.");
        }
        this.fixedAmount = fixedAmount;
    }

    @Override
    public double calculateDiscount(double amount) {
        return Math.min(fixedAmount, amount);
    }
}

