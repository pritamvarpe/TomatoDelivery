package com.tomato.eval;

import com.tomato.order.OrderStatus;
import java.util.UUID;

public record SimulatorResponse(UUID orderId, OrderStatus status, String message) {}
