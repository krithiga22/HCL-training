package com.example.payment.strategy;

import org.springframework.stereotype.Component;

@Component("WALLET")
public class WalletPaymentStrategy implements PaymentStrategy {

    @Override
    public String methodName() {
        return "WALLET";
    }

    @Override
    public String preparePayment(String customerName, double amount) {
        return "Checked wallet balance for " + customerName + " (Rs. " + amount + ")";
    }
}
