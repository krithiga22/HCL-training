package com.practice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private NotificationSender notificationSender;

    @InjectMocks
    private OrderService orderService;

    // 1. Test order creation with mocked dependencies
    @Test
    @DisplayName("Should create and save an order")
    void shouldCreateOrder() {

        // Arrange
        Order order = new Order(
            1, "Laptop", 50000, "PENDING"
        );

        when(repository.save(order)).thenReturn(order);

        // Act
        Order result = orderService.createOrder(order);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Laptop", result.getProductName());
        assertEquals(50000, result.getAmount());
        assertEquals("CREATED", result.getStatus());

        verify(repository, times(1)).save(order);

        verify(notificationSender, times(1))
            .sendNotification("Order created: 1");
    }

    // 2. Test saved entity using ArgumentCaptor
    @Test
    @DisplayName("Should save order with correct details")
    void shouldCaptureSavedOrder() {

        // Arrange
        Order order = new Order(
            2, "Mobile", 20000, "PENDING"
        );

        when(repository.save(order)).thenReturn(order);

        // Act
        orderService.createOrder(order);

        // Capture the order passed to repository.save()
        ArgumentCaptor<Order> captor =
            ArgumentCaptor.forClass(Order.class);

        verify(repository).save(captor.capture());

        Order capturedOrder = captor.getValue();

        // Assert captured object details
        assertEquals(2, capturedOrder.getId());
        assertEquals("Mobile", capturedOrder.getProductName());
        assertEquals(20000, capturedOrder.getAmount());
        assertEquals("CREATED", capturedOrder.getStatus());
    }

    // 3. Test repository response using stubbing
    @Test
    @DisplayName("Should return order by ID")
    void shouldGetOrderById() {

        // Arrange
        Order expectedOrder = new Order(
            3, "Keyboard", 1500, "CREATED"
        );

        when(repository.findById(3))
            .thenReturn(expectedOrder);

        // Act
        Order actualOrder = orderService.getOrder(3);

        // Assert
        assertEquals(expectedOrder, actualOrder);

        verify(repository, times(1)).findById(3);
    }

    // 4. Test notification interaction
    @Test
    @DisplayName("Should send notification after saving order")
    void shouldSendNotificationAfterSaving() {

        // Arrange
        Order order = new Order(
            4, "Mouse", 800, "PENDING"
        );

        when(repository.save(order)).thenReturn(order);

        // Act
        orderService.createOrder(order);

        // Assert
        verify(notificationSender)
            .sendNotification("Order created: 4");
    }

    // 5. Test null order exception
    @Test
    @DisplayName("Should throw exception for null order")
    void shouldThrowExceptionForNullOrder() {

        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> orderService.createOrder(null)
        );

        // Dependencies should not be called
        verify(repository, never()).save(any(Order.class));

        verifyNoInteractions(notificationSender);
    }
}
