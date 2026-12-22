package com.tomato.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PlaceOrderRequest(
        @NotNull UUID restaurantId,
        @NotNull @DecimalMin("0.0") Double deliveryLatitude,
        @NotNull @DecimalMin("0.0") Double deliveryLongitude,
        @NotEmpty @Valid List<OrderItemRequest> items
) {
    public record OrderItemRequest(
            @NotBlank String name,
            @Min(1) int quantity,
            @NotNull @DecimalMin("0.0") BigDecimal unitPrice
    ) {}
}
