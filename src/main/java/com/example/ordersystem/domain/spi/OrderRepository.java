package com.example.ordersystem.domain.spi;
import com.example.ordersystem.domain.model.Order;
import com.example.ordersystem.domain.model.OrderId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository {
    Optional<Order> findById(OrderId orderId);
    void save(Order order);
}
