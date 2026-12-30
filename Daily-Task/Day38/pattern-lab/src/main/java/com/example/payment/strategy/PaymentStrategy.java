package com.example.payment.strategy;

/**
 * Strategy interface for interchangeable payment methods (Card, UPI, Wallet).
 */
public interface PaymentStrategy {

    String methodName();

    String preparePayment(String customerName, double amount);
}
