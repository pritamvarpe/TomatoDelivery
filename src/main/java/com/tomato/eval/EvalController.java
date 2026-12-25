package com.tomato.eval;

import com.tomato.dispatch.GeoDispatchService;
import com.tomato.order.Order;
import com.tomato.order.OrderRepository;
import com.tomato.order.OrderResponse;
import com.tomato.payment.PaymentService;
import com.tomato.payment.WebhookRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/eval")
@Tag(name = "Eval (Admin)")
public class EvalController {

    private final OrderRepository orderRepository;
    private final GeoDispatchService geoDispatchService;
    private final PaymentService paymentService;
    private final OrderSimulator orderSimulator;

    @Value("${app.eval.enabled:false}")
    private boolean evalEnabled;

    public EvalController(OrderRepository orderRepository,
                          GeoDispatchService geoDispatchService,
                          PaymentService paymentService,
                          OrderSimulator orderSimulator) {
        this.orderRepository = orderRepository;
        this.geoDispatchService = geoDispatchService;
        this.paymentService = paymentService;
        this.orderSimulator = orderSimulator;
    }

    @GetMapping("/orders")
    @Operation(summary = "Admin — list all orders")
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from).toList();
    }

    @PostMapping("/dispatch/{orderId}")
    @Operation(summary = "Admin — manually trigger dispatch for an order")
    public ResponseEntity<Void> triggerDispatch(@PathVariable UUID orderId) {
        checkEnabled();
        geoDispatchService.dispatch(orderId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/simulate-webhook")
    @Operation(summary = "Admin — simulate a payment webhook event")
    public ResponseEntity<Void> simulateWebhook(@RequestBody WebhookRequest request) {
        checkEnabled();
        paymentService.handleWebhook(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/simulate-full-order")
    @Operation(summary = "Admin — simulate full order flow for testing")
    public ResponseEntity<String> simulateFullOrder(@RequestParam UUID orderId) {
        checkEnabled();
        String eventId = "eval-" + UUID.randomUUID();
        WebhookRequest webhook = new WebhookRequest(eventId, "payment.succeeded",
                orderId, "eval-txn-" + UUID.randomUUID());
        paymentService.handleWebhook(webhook);
        geoDispatchService.dispatch(orderId);
        return ResponseEntity.ok("Simulated payment + dispatch for order " + orderId);
    }

    @PostMapping("/simulate")
    @Operation(summary = "Admin — simulate a full order from scratch")
    public SimulatorResponse simulate(@RequestParam UUID customerId,
                                      @RequestParam UUID restaurantId,
                                      @RequestParam double lat,
                                      @RequestParam double lng) {
        checkEnabled();
        return orderSimulator.simulate(customerId, restaurantId, lat, lng);
    }

    private void checkEnabled() {
        if (!evalEnabled) throw new UnsupportedOperationException("Eval endpoints are disabled");
    }
}
