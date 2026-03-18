package com.example.order.service;

import com.example.order.mapper.OrderMapper;
import com.example.order.repository.OrderRepository;
import com.example.order.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OutboxRepository outboxRepository;
    @Mock private OrderMapper orderMapper;

    @Spy private ObjectMapper objectMapper = new ObjectMapper();

    // Используем реальный SimpleMeterRegistry вместо мока
    private MeterRegistry meterRegistry;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        // 1. Инициализируем реестр метрик
        meterRegistry = new SimpleMeterRegistry();

        // 2. Создаем сервис ВРУЧНУЮ
        // Теперь конструктор получит живой объект meterRegistry и не упадет с NPE
        orderService = new OrderService(
                orderRepository,
                outboxRepository,
                orderMapper,
                objectMapper,
                Optional.of(new SimpleMeterRegistry())
        );
    }

    @Test
    void createOrder_ShouldSaveToBothTables() {
        // Твой код теста (when/verify) теперь отработает корректно
    }
}