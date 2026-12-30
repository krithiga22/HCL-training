package com.example.payment.adapter;

import com.example.payment.factory.PaymentProviderFactory.PaymentProvider;
import com.example.payment.model.PaymentModels.PaymentRequest;
import com.example.payment.model.PaymentModels.ProviderResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Adapter pattern: bridges our application's PaymentProvider interface
 * with a fake third-party gateway that uses incompatible method names and DTOs.
 * No real payment gateway or credentials are used.
 */
@Component("GATEWAY")
public class ThirdPartyGatewayAdapter implements PaymentProvider {

    private final FakeThirdPartyGateway gateway = new FakeThirdPartyGateway();

    @Override
    public String providerName() {
        return "GATEWAY";
    }

    @Override
    public ProviderResponse execute(PaymentRequest request) {
        // Convert our request -> third-party request
        long amountInPaise = Math.round(request.amount() * 100);
        ExternalChargeRequest externalRequest = new ExternalChargeRequest(
                request.customerName(),
                request.paymentType(),
                amountInPaise
        );

        // Call incompatible third-party method
        ExternalChargeResult externalResult = gateway.chargeCustomer(externalRequest);

        // Convert third-party response -> our application response
        String status = externalResult.approved() ? "SUCCESS" : "FAILED";
        return new ProviderResponse(status, externalResult.extRefCode(), "Processed via FakeThirdPartyGateway");
    }

    // --- Fake incompatible third-party API ---

    record ExternalChargeRequest(String payer, String channel, long paise) {
    }

    record ExternalChargeResult(boolean approved, String extRefCode) {
    }

    static class FakeThirdPartyGateway {
        ExternalChargeResult chargeCustomer(ExternalChargeRequest req) {
            String ref = "EXT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            return new ExternalChargeResult(req.paise() > 0, ref);
        }
    }
}
