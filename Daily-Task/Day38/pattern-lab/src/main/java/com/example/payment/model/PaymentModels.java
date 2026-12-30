package com.example.payment.model;

/**
 * Simple request and response records used across the payment module.
 */
public final class PaymentModels {

    private PaymentModels() {
    }

    public record PaymentRequest(
            String customerName,
            String paymentType,
            String providerType,
            double amount) {
    }

    public record ProviderResponse(
            String status,
            String transactionRef,
            String message) {
    }
}
