package com.example.ordersystem.application.service;

import com.example.ordersystem.application.api.CreateOrderLine;
import com.example.ordersystem.application.api.PlaceOrderCommand;
import com.example.ordersystem.domain.model.OrderId;
import com.example.ordersystem.domain.spi.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderApplicationServiceTest {

    private OrderRepository orderRepository;
    private OrderApplicationService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        orderService = new OrderApplicationService(orderRepository);
    }

    @Test
    void placeOrder_savesOrderAndReturnsId() {
        // given
        var lineItem = new CreateOrderLine(UUID.randomUUID(), 2, new BigDecimal("10.00"));

        // when
        OrderId orderId = orderService.placeOrder(new PlaceOrderCommand(List.of(lineItem)));

        // then
        assertThat(orderId).isNotNull();
        verify(orderRepository, times(1)).save(any());
    }

    @Test
    void placeOrder_failsWhenNoLineItems() {
        // when / then
        assertThatThrownBy(() -> orderService.placeOrder(new PlaceOrderCommand(List.of())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one line item");

        verifyNoInteractions(orderRepository);
    }

    @Test
    void placeOrder_failsWhenDuplicateProducts() {
        UUID productId = UUID.randomUUID();

        var line1 = new CreateOrderLine(productId, 1, new BigDecimal("5.00"));
        var line2 = new CreateOrderLine(productId, 2, new BigDecimal("10.00"));

        assertThatThrownBy(() -> orderService.placeOrder(new PlaceOrderCommand(List.of(line1, line2))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("duplicate products");

        verifyNoInteractions(orderRepository);
    }
}
