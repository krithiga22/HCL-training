package com.example.payment.service;

import com.example.payment.builder.PaymentReceipt;
import com.example.payment.factory.PaymentProviderFactory;
import com.example.payment.factory.PaymentProviderFactory.PaymentProvider;
import com.example.payment.model.PaymentModels.PaymentRequest;
import com.example.payment.model.PaymentModels.ProviderResponse;
import com.example.payment.strategy.PaymentStrategy;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * Coordinates the full fake payment flow without if-else chains:
 * Strategy Map -> Factory -> Provider (or Adapter) -> Builder receipt.
 */
@Service
public class PaymentService {

    private final Map<String, PaymentStrategy> strategies;
    private final PaymentProviderFactory providerFactory;

    // Spring Boot automatically injects all PaymentStrategy beans keyed by @Component name
    public PaymentService(
            Map<String, PaymentStrategy> strategies,
            PaymentProviderFactory providerFactory) {
        this.strategies = strategies;
        this.providerFactory = providerFactory;
    }

    public PaymentReceipt process(PaymentRequest request) {
        String methodKey = request.paymentType() == null ? "" : request.paymentType().trim().toUpperCase();
        PaymentStrategy strategy = strategies.get(methodKey);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment type: " + request.paymentType()
                    + ". Available: " + strategies.keySet());
        }

        String prepMessage = strategy.preparePayment(request.customerName(), request.amount());
        System.out.println("  [Strategy] " + prepMessage);

        PaymentProvider provider = providerFactory.getProvider(request.providerType());
        System.out.println("  [Factory]  Selected provider: " + provider.providerName());

        ProviderResponse response = provider.execute(request);
        System.out.println("  [Provider] " + response.message() + " -> " + response.status());

        return PaymentReceipt.builder()
                .receiptId("RCPT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .customerName(request.customerName())
                .paymentMethod(strategy.methodName())
                .providerName(provider.providerName())
                .amount(request.amount())
                .transactionStatus(response.status())
                .transactionReference(response.transactionRef())
                .build();
    }
}
