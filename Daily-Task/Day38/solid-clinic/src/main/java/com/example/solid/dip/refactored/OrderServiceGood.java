package com.example.solid.dip.refactored;

/**
 * DIP REFACTORED:
 * Both high-level OrderService and low-level senders depend on the NotificationSender abstraction.
 * Implementation is injected through the constructor (easy to swap & mock in tests).
 */
public class OrderServiceGood {

    public interface NotificationSender {
        void send(String message);
    }

    public static class EmailSender implements NotificationSender {
        @Override
        public void send(String message) {
            System.out.println("EMAIL: " + message);
        }
    }

    public static class SmsSender implements NotificationSender {
        @Override
        public void send(String message) {
            System.out.println("SMS: " + message);
        }
    }

    public static class OrderService {
        private final NotificationSender sender;

        public OrderService(NotificationSender sender) {
            this.sender = sender;
        }

        public void placeOrder(String item) {
            sender.send("Order placed for " + item);
        }
    }
}
