
package com.practice;

public class OrderService {

    private final OrderRepository repository;
    private final NotificationSender notificationSender;

    public OrderService(
            OrderRepository repository,
            NotificationSender notificationSender) {

        this.repository = repository;
        this.notificationSender = notificationSender;
    }

    public Order createOrder(Order order) {

        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        order.setStatus("CREATED");

        Order savedOrder = repository.save(order);

        notificationSender.sendNotification(
            "Order created: " + savedOrder.getId()
        );

        return savedOrder;
    }

    public Order getOrder(int id) {

        return repository.findById(id);
    }
}
