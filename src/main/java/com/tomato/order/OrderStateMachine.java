package com.tomato.order;

import com.tomato.common.exception.IllegalStateTransitionException;

import java.util.Map;
import java.util.Set;

public class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            OrderStatus.PLACED,     Set.of(OrderStatus.ACCEPTED, OrderStatus.CANCELLED),
            OrderStatus.ACCEPTED,   Set.of(OrderStatus.READY, OrderStatus.CANCELLED),
            OrderStatus.READY,      Set.of(OrderStatus.PICKED_UP),
            OrderStatus.PICKED_UP,  Set.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED,  Set.of(),
            OrderStatus.CANCELLED,  Set.of()
    );

    public static void validate(OrderStatus current, OrderStatus next) {
        if (!ALLOWED.getOrDefault(current, Set.of()).contains(next)) {
            throw new IllegalStateTransitionException(
                    "Cannot transition order from " + current + " to " + next);
        }
    }
}
