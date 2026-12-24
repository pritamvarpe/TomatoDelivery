package com.tomato.order;

import com.tomato.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders")
public class OrderController {

    private final OrderService orderService;
    private final DelayClassificationService delayClassificationService;

    public OrderController(OrderService orderService,
                           DelayClassificationService delayClassificationService) {
        this.orderService = orderService;
        this.delayClassificationService = delayClassificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Place a new order")
    public OrderResponse placeOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PlaceOrderRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return orderService.placeOrder(user, request, idempotencyKey);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID")
    public OrderResponse getOrder(@PathVariable UUID orderId) {
        return orderService.getOrder(orderId);
    }

    @GetMapping("/my")
    @Operation(summary = "Get current customer's orders")
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal User user) {
        return orderService.getMyOrders(user);
    }

    @PatchMapping("/{orderId}/status")
    @Operation(summary = "Update order status (restaurant/rider use)")
    public OrderResponse updateStatus(@PathVariable UUID orderId,
                                      @RequestParam OrderStatus status) {
        return orderService.updateStatus(orderId, status);
    }

    @GetMapping("/{orderId}/delay-status")
    @Operation(summary = "Get delay classification for an order")
    public DelayResponse getDelayStatus(@PathVariable UUID orderId) {
        return delayClassificationService.classify(orderId);
    }
}
