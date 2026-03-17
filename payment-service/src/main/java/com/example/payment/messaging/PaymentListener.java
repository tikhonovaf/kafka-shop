package com.example.payment.messaging;

import com.example.common.events.OrderPlacedEvent;
import com.example.common.events.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentListener {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Явный конструктор — Spring сам внедрит зависимость
    public PaymentListener(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "orders-placed")
    public void processPayment(OrderPlacedEvent event) {
        // Логика обработки
        boolean isSuccess = event.getTotalAmount().doubleValue() < 10000;

        PaymentProcessedEvent result = new PaymentProcessedEvent(
                event.getOrderId(),
                isSuccess,
                isSuccess ? "Success" : "Insufficient funds"
        );

        kafkaTemplate.send("payment-results", result.getOrderId().toString(), result);
    }
}