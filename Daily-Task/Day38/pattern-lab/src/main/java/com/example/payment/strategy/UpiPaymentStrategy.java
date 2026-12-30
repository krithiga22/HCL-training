package com.example.payment.strategy;

import org.springframework.stereotype.Component;

@Component("UPI")
public class UpiPaymentStrategy implements PaymentStrategy {

    @Override
    public String methodName() {
        return "UPI";
    }

    @Override
    public String preparePayment(String customerName, double amount) {
        return "Verified UPI handle for " + customerName + " (Rs. " + amount + ")";
    }
}
