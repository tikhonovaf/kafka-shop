package com.example.order.mapper;

import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    // Превращаем запрос в сущность БД
    // Поле id генерируем вручную или в сервисе, если его нет в запросе
    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())")
    @Mapping(target = "status", constant = "NEW")
//    @Mapping(target = "totalAmount", source = "amount")
    Order toEntity(OrderRequest request);

    // Превращаем сущность БД в ответ API
    @Mapping(target = "orderId", source = "id")
//    @Mapping(target = "amount", source = "totalAmount")
    OrderResponse toResponse(Order entity);
}