package com.example.practice;

import com.example.practice.notification.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Exercise 3: Demonstrates why constructor injection is easier to unit test
 * than field injection.
 */
class InjectionComparisonTest {

    // 1. Constructor Injection: dependency can be final and passed directly in tests
    static class ConstructorOrderService {
        private final NotificationService notificationService;

        ConstructorOrderService(NotificationService notificationService) {
            this.notificationService = notificationService;
        }

        String confirmOrder(String orderId) {
            String message = "Order " + orderId + " confirmed";
            notificationService.sendNotification(message);
            return message;
        }
    }

    // 2. Field Injection: dependency cannot be final and stays null outside Spring unless reflection is used
    static class FieldOrderService {
        @Autowired
        private NotificationService notificationService;

        String confirmOrder(String orderId) {
            String message = "Order " + orderId + " confirmed";
            notificationService.sendNotification(message);
            return message;
        }
    }

    @Test
    void constructorInjectionIsDirectlyTestableWithoutSpring() {
        StringBuilder captured = new StringBuilder();
        NotificationService stub = captured::append;

        ConstructorOrderService service = new ConstructorOrderService(stub);
        String result = service.confirmOrder("ORD-101");

        assertEquals("Order ORD-101 confirmed", result);
        assertEquals("Order ORD-101 confirmed", captured.toString());
    }

    @Test
    void fieldInjectionFailsWithoutSpringOrReflection() throws Exception {
        FieldOrderService service = new FieldOrderService();

        // Without Spring or reflection, the @Autowired field remains null
        assertThrows(NullPointerException.class, () -> service.confirmOrder("ORD-102"));

        // Workaround without Spring requires reflection
        StringBuilder captured = new StringBuilder();
        NotificationService stub = captured::append;
        Field field = FieldOrderService.class.getDeclaredField("notificationService");
        field.setAccessible(true);
        field.set(service, stub);

        assertEquals("Order ORD-102 confirmed", service.confirmOrder("ORD-102"));
        assertEquals("Order ORD-102 confirmed", captured.toString());
    }
}
