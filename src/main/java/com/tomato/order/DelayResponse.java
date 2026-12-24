package com.tomato.order;

import java.util.UUID;

public record DelayResponse(
        UUID orderId,
        OrderStatus orderStatus,
        DelayStatus delayStatus,
        String reason
) {}
