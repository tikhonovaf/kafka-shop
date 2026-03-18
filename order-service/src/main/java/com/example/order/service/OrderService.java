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
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Counter;

@Slf4j
@Service
//@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final OrderMapper orderMapper;
    private final ObjectMapper objectMapper; // Для сериализации события в JSON

    // Метрики
    private final Counter orderCreatedCounter;
    private final Counter orderFailedCounter;

    public OrderService(OrderRepository orderRepository,
                        OutboxRepository outboxRepository,
                        OrderMapper orderMapper,
                        ObjectMapper objectMapper,
                        Optional<MeterRegistry> meterRegistryOpt) {

        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
        this.orderMapper = orderMapper;
        this.objectMapper = objectMapper;

        MeterRegistry registry = meterRegistryOpt.orElseGet(SimpleMeterRegistry::new);

        this.orderCreatedCounter = Counter.builder("orders_created_total")
                .description("Общее количество созданных заказов")
                .tag("service", "order-service")
                .tag("status", "success")
                .register(registry);

        this.orderFailedCounter = Counter.builder("orders_created_total")
                .description("Общее количество ошибок при создании заказов")
                .tag("service", "order-service")
                .tag("status", "error")
                .register(registry);
    }


    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID id) {
        return orderRepository.findById(id)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Начало процесса создания заказа для клиента: {}", request.getCustomerId());

        try {
            // 1. Маппинг DTO -> Order
            Order order = orderMapper.toEntity(request);

            // 2. Сохранение заказа (ID сгенерируется автоматически через @GeneratedValue)
            Order savedOrder = orderRepository.save(order);

            // 3. Создание записи в Outbox для Kafka
            saveOutboxEvent(savedOrder);

            // 4. Инкремент метрики успеха
            orderCreatedCounter.increment();

            log.info("Заказ успешно создан с ID: {}", savedOrder.getId());
            return orderMapper.toResponse(savedOrder);

        } catch (Exception e) {
            // 5. Инкремент метрики ошибки
            orderFailedCounter.increment();
            log.error("Критическая ошибка при создании заказа: {}", e.getMessage());
            // Пробрасываем как Runtime, чтобы транзакция откатилась,
            // но нам не нужно было писать throws в заголовке метода
            throw new RuntimeException("Mapping or Database error", e);        }
    }

    private void saveOutboxEvent(Order order) throws JsonProcessingException {
        String payload = objectMapper.writeValueAsString(order);

        OutboxEvent event = OutboxEvent.builder()
                .topic("orders-placed")
                .payload(payload)
                .build();

        outboxRepository.save(event);
        log.debug("Событие Outbox сохранено для заказа: {}", order.getId());
    }
}
