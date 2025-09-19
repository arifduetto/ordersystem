package com.example.ordersystem.application.api;

import com.example.ordersystem.domain.model.Order;
import com.example.ordersystem.domain.model.OrderId;

import java.util.Optional;

public interface OrderServicePort {
    OrderId placeOrder(PlaceOrderCommand command);
    Optional<Order> findById(OrderId orderId);
}
