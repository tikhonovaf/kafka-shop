package com.example.order.controller;

import com.example.order.api.OrdersApi;
import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class OrderController implements OrdersApi {

    private final OrderService orderService;

    /**
     * Создание заказа.
     * Аннотации валидации (@Valid) и маппинга путей уже есть в интерфейсе OrdersApi.
     */
    @Override
    public ResponseEntity<OrderResponse> createOrder(OrderRequest orderRequest) {
        log.info("Received request to create order for customer: {}", orderRequest.getCustomerId());

        // Бизнес-логика вынесена в сервис
        OrderResponse response = orderService.createOrder(orderRequest);

        log.info("Order successfully created with id: {}", response.getOrderId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Пример получения заказа по ID (если вы добавили это в openapi.yaml)
     */
    @Override
    public ResponseEntity<OrderResponse> getOrderById(java.util.UUID id) {
        log.debug("Fetching order details for id: {}", id);
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
}