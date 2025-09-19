package com.example.ordersystem.domain.model;

import com.example.ordersystem.domain.model.Order;
import com.example.ordersystem.domain.model.OrderId;
import com.example.ordersystem.domain.model.OrderLine;
import com.example.ordersystem.domain.model.ProductId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class OrderTest {

    @Test
    void orderMustHaveAtLeastOneLine() {
        assertThatThrownBy(() -> new Order(OrderId.newId(), List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one line item");
    }

    @Test
    void lineQuantityMustBeGreaterThanZero() {
        assertThatThrownBy(() -> new OrderLine(new ProductId(java.util.UUID.randomUUID()), 0, BigDecimal.TEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be > 0");
    }

    @Test
    void linePriceMustBeGreaterThanZero() {
        assertThatThrownBy(() -> new OrderLine(new ProductId(java.util.UUID.randomUUID()), 1, BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Price must be > 0");
    }

    @Test
    void orderTotalIsSumOfLineTotals() {
        var line1 = new OrderLine(new ProductId(java.util.UUID.randomUUID()), 2, new BigDecimal("5.00")); // 10
        var line2 = new OrderLine(new ProductId(java.util.UUID.randomUUID()), 1, new BigDecimal("12.50")); // 12.5

        var order = new Order(OrderId.newId(), List.of(line1, line2));

        assertThat(order.totalAmount()).isEqualByComparingTo("22.50");
    }

    @Test
    void orderLinesAreImmutable() {
        var line = new OrderLine(new ProductId(java.util.UUID.randomUUID()), 1, BigDecimal.ONE);
        var order = new Order(OrderId.newId(), List.of(line));

        assertThatThrownBy(() -> order.orderLines().add(line))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
