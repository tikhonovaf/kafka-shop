package com.example.order.outbox;

import com.example.order.repository.OutboxRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Slf4j
public class OutboxProcessor {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final Counter outboxSentCounter;
    private final Counter outboxFailedCounter;

    public OutboxProcessor(OutboxRepository outboxRepository,
                           KafkaTemplate<String, Object> kafkaTemplate,
                           Optional<MeterRegistry> meterRegistryOpt) {

        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;

        // Если Observability отключена (например, в тестах) — используем SimpleMeterRegistry
        MeterRegistry registry = meterRegistryOpt.orElseGet(SimpleMeterRegistry::new);

        this.outboxSentCounter = Counter.builder("outbox.sent.total")
                .description("Количество успешно отправленных outbox-событий")
                .tag("service", "order-service")
                .register(registry);

        this.outboxFailedCounter = Counter.builder("outbox.failed.total")
                .description("Количество ошибок при отправке outbox-событий")
                .tag("service", "order-service")
                .register(registry);
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void processOutbox() {
        var events = outboxRepository.findAll();

        if (events.isEmpty()) {
            return;
        }

        log.info("Найдено {} событий в Outbox для отправки", events.size());

        events.forEach(event -> {
            try {
                kafkaTemplate.send(event.getTopic(), event.getId().toString(), event.getPayload())
                        .whenComplete((result, ex) -> {
                            if (ex == null) {
                                outboxRepository.delete(event);
                                outboxSentCounter.increment();
                            } else {
                                log.error("Ошибка при публикации в Kafka: {}", ex.getMessage());
                                outboxFailedCounter.increment();
                            }
                        });
            } catch (Exception e) {
                log.error("Критическая ошибка при обработке Outbox: {}", e.getMessage());
                outboxFailedCounter.increment();
            }
        });
    }
}
