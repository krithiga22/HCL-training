package com.example.payment;

import com.example.payment.builder.PaymentReceipt;
import com.example.payment.model.PaymentModels.PaymentRequest;
import com.example.payment.service.PaymentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class PaymentLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentLabApplication.class, args);
    }

    @Bean
    CommandLineRunner demo(PaymentService paymentService) {
        return args -> {
            List<PaymentRequest> requests = List.of(
                    new PaymentRequest("Ananya", "CARD", "INTERNAL", 1500.00),
                    new PaymentRequest("Karthik", "UPI", "GATEWAY", 499.50),
                    new PaymentRequest("Divya", "WALLET", "GATEWAY", 250.00)
            );

            System.out.println("\n=== Day 38 Pattern Lab - Fake Payment Executions ===");
            for (PaymentRequest req : requests) {
                System.out.println("\nProcessing: " + req.paymentType() + " via " + req.providerType());
                PaymentReceipt receipt = paymentService.process(req);
                System.out.println("  [Builder]  " + receipt);
            }
            System.out.println("\n=== Done (All fake transactions, no real money moved) ===");
        };
    }
}
