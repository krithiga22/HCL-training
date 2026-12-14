package com.example.practice.notification;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class NotificationRunner implements CommandLineRunner {

    private final NotificationService notificationService;

    public NotificationRunner(@Qualifier("smsService") NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void run(String... args) {
        notificationService.sendNotification("Your order has been confirmed!");
    }
}
