package com.example.payment.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"orders-placed", "payment-results"})
@ActiveProfiles("test") // Используйте отдельный файл application-test.yml
class PaymentListenerTest {

	@Test
	void contextLoads() {
		// Проверка, что контекст поднимается с встроенной Кафкой
	}
}
