package com.example.assignment10;

/**
 * Common interface for interchangeable discount algorithms (Strategy Pattern).
 */
public interface DiscountStrategy {

    double calculateDiscount(double amount);
}

