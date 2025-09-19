package com.example.ordersystem.application.api;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateOrderLine(UUID productId, int quantity, BigDecimal unitPrice) { }
