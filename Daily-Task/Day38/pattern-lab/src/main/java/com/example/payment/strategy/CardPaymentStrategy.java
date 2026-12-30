package com.example.payment.strategy;

import org.springframework.stereotype.Component;

@Component("CARD")
public class CardPaymentStrategy implements PaymentStrategy {

    @Override
    public String methodName() {
        return "CARD";
    }

    @Override
    public String preparePayment(String customerName, double amount) {
        return "Validated card details for " + customerName + " (Rs. " + amount + ")";
    }
}
