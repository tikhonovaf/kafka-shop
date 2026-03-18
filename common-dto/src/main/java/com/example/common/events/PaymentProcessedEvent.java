package com.example.common.events;

import java.util.UUID;

public record PaymentProcessedEvent(
        UUID orderId,
        boolean success,
        String reason
) {}
