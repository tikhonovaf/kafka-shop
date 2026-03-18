package com.example.order.mapper;

import com.example.order.dto.OrderRequest;
import com.example.order.model.Order;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class OrderMapperTest {

    private final OrderMapper mapper = Mappers.getMapper(OrderMapper.class);

    @Test
    void shouldMapRequestToOrder() {
        OrderRequest request = new OrderRequest();
        request.setCustomerId(UUID.randomUUID());
        request.setAmount(150.00);

        Order order = mapper.toEntity(request);

        assertThat(order.getCustomerId()).isEqualTo(request.getCustomerId());
        assertThat(order.getAmount()).isEqualByComparingTo("150.00");
        assertThat(order.getStatus()).isEqualTo("NEW");
    }
}