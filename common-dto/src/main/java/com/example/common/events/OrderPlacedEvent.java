package com.example.common.events;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor  // Нужен для десериализации Jackson (Kafka)
@AllArgsConstructor // Генерирует конструктор со всеми полями
public class OrderPlacedEvent {
    private UUID orderId;
    private UUID customerId;
    private BigDecimal totalAmount;
}