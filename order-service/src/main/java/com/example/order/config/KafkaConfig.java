package com.example.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.util.Map;

@Configuration
public class KafkaConfig {

    // Автоматическое создание топика при старте (удобно для разработки)
    @Bean
    public NewTopic ordersPlacedTopic() {
        return TopicBuilder.name("orders-placed")
                .partitions(3) // Для масштабируемости
                .replicas(1)   // Для локального окружения 1, в проде будет 3
                .build();
    }

    @Bean
    public NewTopic paymentResultsTopic() {
        return TopicBuilder.name("payment-results")
                .partitions(3)
                .build();
    }
}
