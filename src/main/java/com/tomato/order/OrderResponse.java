package com.tomato.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID customerId,
        UUID restaurantId,
        UUID riderId,
        OrderStatus status,
        BigDecimal total,
        Double deliveryLatitude,
        Double deliveryLongitude,
        List<ItemResponse> items,
        LocalDateTime createdAt
) {
    public record ItemResponse(UUID id, String name, int quantity, BigDecimal unitPrice) {}

    public static OrderResponse from(Order order) {
        List<ItemResponse> items = order.getItems().stream()
                .map(i -> new ItemResponse(i.getId(), i.getName(), i.getQuantity(), i.getUnitPrice()))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getRestaurant().getId(),
                order.getRider() != null ? order.getRider().getId() : null,
                order.getStatus(),
                order.getTotal(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                items,
                order.getCreatedAt()
        );
    }
}
