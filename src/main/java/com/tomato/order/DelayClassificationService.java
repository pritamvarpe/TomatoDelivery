package com.tomato.order;

import com.tomato.common.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class DelayClassificationService {

    // Thresholds in minutes
    private static final long AT_RISK_MINUTES = 20;
    private static final long DELAYED_MINUTES = 35;

    private final OrderRepository orderRepository;

    public DelayClassificationService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public DelayResponse classify(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        // Terminal states — no delay applicable
        if (order.getStatus() == OrderStatus.DELIVERED ||
                order.getStatus() == OrderStatus.CANCELLED) {
            return new DelayResponse(orderId, order.getStatus(), DelayStatus.ON_TIME,
                    "Order is already " + order.getStatus().name().toLowerCase());
        }

        long minutesSincePlaced = ChronoUnit.MINUTES.between(order.getCreatedAt(), LocalDateTime.now());

        DelayStatus delayStatus;
        String reason;

        if (minutesSincePlaced >= DELAYED_MINUTES) {
            delayStatus = DelayStatus.DELAYED;
            reason = "Order has been active for " + minutesSincePlaced + " minutes";
        } else if (minutesSincePlaced >= AT_RISK_MINUTES) {
            delayStatus = DelayStatus.AT_RISK;
            reason = "Order is taking longer than expected (" + minutesSincePlaced + " minutes)";
        } else {
            delayStatus = DelayStatus.ON_TIME;
            reason = "Order is progressing normally";
        }

        return new DelayResponse(orderId, order.getStatus(), delayStatus, reason);
    }
}
