package com.tomato.payment;

import java.util.UUID;

public record WebhookRequest(
        String eventId,
        String eventType,   // payment.succeeded | payment.failed
        UUID orderId,
        String transactionReference
) {}
