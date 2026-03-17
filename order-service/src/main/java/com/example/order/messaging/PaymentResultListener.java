package com.example.order.messaging;

import com.example.common.events.PaymentProcessedEvent;
import com.example.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentResultListener {

    private final OrderRepository orderRepository;

    @KafkaListener(topics = "payment-results", groupId = "order-service-group")
    public void handlePaymentResult(PaymentProcessedEvent event) {
        log.info("Получен результат оплаты для заказа: {}", event.getOrderId());

        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            if (event.isSuccess()) {
                order.setStatus("PAID");
            } else {
                order.setStatus("FAILED");
                log.warn("Оплата не прошла: {}", event.getReason());
            }
            orderRepository.save(order);
        });
    }
}