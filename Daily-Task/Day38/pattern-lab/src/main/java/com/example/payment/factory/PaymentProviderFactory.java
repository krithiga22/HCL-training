package com.example.payment.factory;

import com.example.payment.model.PaymentModels.PaymentRequest;
import com.example.payment.model.PaymentModels.ProviderResponse;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Factory pattern: selects and returns the right PaymentProvider
 * based on the requested provider type, keeping selection separate from processing.
 */
@Component
public class PaymentProviderFactory {

    private final Map<String, PaymentProvider> providers;

    public PaymentProviderFactory(Map<String, PaymentProvider> providers) {
        this.providers = providers;
    }

    public PaymentProvider getProvider(String providerType) {
        String key = providerType == null ? "" : providerType.trim().toUpperCase();
        PaymentProvider provider = providers.get(key);
        if (provider == null) {
            throw new IllegalArgumentException("Unsupported provider: " + providerType
                    + ". Available: " + providers.keySet());
        }
        return provider;
    }

    /** Common provider abstraction implemented by InternalBankProvider and ThirdPartyGatewayAdapter. */
    public interface PaymentProvider {
        String providerName();

        ProviderResponse execute(PaymentRequest request);
    }

    /** Simple built-in fake provider (no external adapter needed). */
    @Component("INTERNAL")
    public static class InternalBankProvider implements PaymentProvider {

        @Override
        public String providerName() {
            return "INTERNAL";
        }

        @Override
        public ProviderResponse execute(PaymentRequest request) {
            String ref = "INT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            return new ProviderResponse("SUCCESS", ref, "Processed via InternalBankProvider");
        }
    }
}
