package com.example.ordersystem.infrastructure.rest;

import com.example.ordersystem.application.api.OrderServicePort;
import com.example.ordersystem.domain.model.Order;
import com.example.ordersystem.domain.model.OrderId;
import com.example.ordersystem.domain.model.OrderLine;
import com.example.ordersystem.domain.model.ProductId;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean // Spring injects a Mockito mock here
    private OrderServicePort orderService;

    @Test
    void createOrder_returnsOrderId() throws Exception {
        var request = new CreateOrderRequest(
                List.of(new CreateOrderRequest.Line(UUID.randomUUID(), 2, new BigDecimal("10.00")))
        );

        UUID orderId = UUID.randomUUID();
        Mockito.when(orderService.placeOrder(any())).thenReturn(new OrderId(orderId));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId.toString()));
    }

    @Test
    void getOrder_returnsOrderIfFound() throws Exception {
        UUID orderId = UUID.randomUUID();
        var order = new Order(
                new OrderId(orderId),
                List.of(new OrderLine(new ProductId(UUID.randomUUID()), 1, new BigDecimal("12.50")))
        );

        Mockito.when(orderService.findById(new OrderId(orderId))).thenReturn(Optional.of(order));

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.items[0].quantity").value(1))
                .andExpect(jsonPath("$.total").value(12.50));
    }

    @Test
    void getOrder_returnsNotFoundIfMissing() throws Exception {
        UUID orderId = UUID.randomUUID();
        Mockito.when(orderService.findById(new OrderId(orderId))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isNotFound());
    }
}
