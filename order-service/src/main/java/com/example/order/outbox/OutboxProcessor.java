package com.example.order.outbox;

import com.example.order.repository.OutboxRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxProcessor {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final MeterRegistry registry;

    @Scheduled(fixedDelay = 1000) // Запуск каждую секунду
    @Transactional // Важно: удаление из БД должно быть в транзакции
    public void processOutbox() {
        var events = outboxRepository.findAll();

        if (events.isEmpty()) {
            return;
        }

        log.info("Найдено {} событий в Outbox для отправки", events.size());

        events.forEach(event -> {
            try {
                // 1. Отправляем в Kafka
                // Используем ID события как ключ для сохранения порядка в партициях Kafka
                kafkaTemplate.send(event.getTopic(), event.getId().toString(), event.getPayload())
                        .whenComplete((result, ex) -> {
                            if (ex == null) {
                                // 2. Если отправка успешна, удаляем из БД
                                outboxRepository.delete(event);

                                // 3. Обновляем метрику
                                registry.counter("outbox.sent.total").increment();
                            } else {
                                log.error("Ошибка при публикации в Kafka: {}", ex.getMessage());
                            }
                        });
            } catch (Exception e) {
                log.error("Критическая ошибка при обработке Outbox: {}", e.getMessage());
            }
        });
    }
}