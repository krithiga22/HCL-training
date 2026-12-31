package com.example.assignment10;

/**
 * Demonstrates Constructor Injection & Dependency Inversion:
 * - Depends on the DiscountStrategy interface (abstraction), NOT a concrete class.
 * - Receives the chosen implementation through its constructor.
 * - Switching strategies requires zero changes to DiscountService.
 */
public class DiscountService {

    private final DiscountStrategy discountStrategy;

    public DiscountService(DiscountStrategy discountStrategy) {
        if (discountStrategy == null) {
            throw new IllegalArgumentException("DiscountStrategy must not be null.");
        }
        this.discountStrategy = discountStrategy;
    }

    public double applyDiscount(double amount) {
        double discount = discountStrategy.calculateDiscount(amount);
        return amount - discount;
    }
}

