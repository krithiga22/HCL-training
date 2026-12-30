package com.example.solid.dip.violation;

/**
 * DIP VIOLATION:
 * High-level OrderService depends directly on concrete EmailSender.
 * Switching to SMS requires editing OrderService and makes unit testing hard.
 */
public class OrderServiceBad {

    public static class EmailSender {
        public void send(String message) {
            System.out.println("EMAIL: " + message);
        }
    }

    public static class OrderService {
        private final EmailSender emailSender = new EmailSender(); // Tight coupling!

        public void placeOrder(String item) {
            emailSender.send("Order placed for " + item);
        }
    }
}
