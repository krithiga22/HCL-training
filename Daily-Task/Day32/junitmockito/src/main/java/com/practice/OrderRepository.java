package com.practice;
public interface OrderRepository {

    Order save(Order order);

    Order findById(int id);
}
