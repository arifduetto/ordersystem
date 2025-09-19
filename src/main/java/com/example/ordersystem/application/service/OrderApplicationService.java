package com.example.ordersystem.application.service;

import com.example.ordersystem.application.api.CreateOrderLine;
import com.example.ordersystem.application.api.OrderServicePort;
import com.example.ordersystem.application.api.PlaceOrderCommand;
import com.example.ordersystem.domain.model.Order;
import com.example.ordersystem.domain.model.OrderId;
import com.example.ordersystem.domain.model.OrderLine;
import com.example.ordersystem.domain.model.ProductId;
import com.example.ordersystem.domain.spi.OrderRepository;
import org.jmolecules.ddd.annotation.Service;

import java.util.Optional;

@Service
public class OrderApplicationService implements OrderServicePort {

    private final OrderRepository orderRepository;

    public OrderApplicationService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public OrderId placeOrder(PlaceOrderCommand command) {
        var lineItems = command.lineItems();
        if (lineItems == null || lineItems.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one line item");
        }

        // rule: no duplicate products
        var productIds = lineItems.stream().map(CreateOrderLine::productId).toList();
        var uniqueProductIds = new java.util.HashSet<>(productIds);
        if (uniqueProductIds.size() != productIds.size()) {
            throw new IllegalArgumentException("Order contains duplicate products");
        }

        var orderLines = lineItems.stream()
                .map(li -> new OrderLine(
                        new ProductId(li.productId()),
                        li.quantity(),
                        li.unitPrice()
                ))
                .toList();

        var order = new Order(OrderId.newId(), orderLines);

        orderRepository.save(order);

        return order.id();
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        return orderRepository.findById(orderId);
    }
}
