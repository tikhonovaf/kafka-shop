package com.example.order;

import com.example.order.model.Order;
import com.example.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldSaveOrderAndApplyFlywayMigrations() {
        // Given
        Order order = Order.builder()
                .customerId(UUID.randomUUID())   // <-- ПРОВЕРЬТЕ ЭТО ИМЯ
                .totalAmount(new BigDecimal("100.50")) // <-- И ЭТО
                .status("NEW")
                .build();

        // When
        Order savedOrder = orderRepository.save(order);

        // Then
        assertThat(savedOrder.getId()).isNotNull();
        // Проверяем, что Flyway создал таблицу и мы смогли в нее записать
        assertThat(orderRepository.findById(savedOrder.getId())).isPresent();
    }
}