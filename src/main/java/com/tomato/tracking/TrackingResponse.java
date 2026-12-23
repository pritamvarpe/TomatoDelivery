package com.tomato.tracking;

import com.tomato.order.OrderStatus;

import java.util.UUID;

public record TrackingResponse(
        UUID orderId,
        OrderStatus status,
        Double riderLatitude,
        Double riderLongitude,
        Integer etaMinutes
) {}
