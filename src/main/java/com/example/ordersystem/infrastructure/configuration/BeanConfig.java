package com.example.ordersystem.infrastructure.configuration;

import com.example.ordersystem.application.api.OrderServicePort;
import com.example.ordersystem.application.service.OrderApplicationService;
import com.example.ordersystem.domain.spi.OrderRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public OrderServicePort orderServicePort(OrderRepository orderRepository) {
        // Pure application service, no Spring annotations
        return new OrderApplicationService(orderRepository);
    }
}
