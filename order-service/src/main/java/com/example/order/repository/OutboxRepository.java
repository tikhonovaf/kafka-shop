package com.example.order.repository;

import com.example.order.model.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {
    // Здесь можно будет добавить метод для поиска самых старых событий,
    // если вы захотите обрабатывать их в порядке очереди.
}