package com.example.order.service;

import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.exception.OrderNotFoundException;
import com.example.order.mapper.OrderMapper;
import com.example.order.model.Order;
import com.example.order.model.OutboxEvent;
import com.example.order.repository.OrderRepository;
import com.example.order.repository.OutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final OrderMapper orderMapper;
    private final ObjectMapper objectMapper; // Для сериализации события в JSON

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID id) {
        return orderRepository.findById(id)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // 1. Маппим и сохраняем заказ
        Order order = orderMapper.toEntity(request);
        Order savedOrder = orderRepository.save(order);

        // 2. Создаем событие для Kafka в ту же транзакцию (Outbox)
        saveOutboxEvent(savedOrder);

        log.info("Order created and outbox event registered: {}", savedOrder.getId());
        return orderMapper.toResponse(savedOrder);
    }

    private void saveOutboxEvent(Order order) {
        try {
            // Превращаем данные заказа в JSON строку для хранения в БД
            String payload = objectMapper.writeValueAsString(order);

            OutboxEvent event = OutboxEvent.builder()
                    .topic("orders-placed")
                    .payload(payload)
                    .build();

            outboxRepository.save(event);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize order event", e);
            throw new RuntimeException("Event serialization failed");
        }
    }
}