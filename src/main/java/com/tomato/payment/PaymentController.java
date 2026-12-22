package com.tomato.payment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final HmacService hmacService;

    public PaymentController(PaymentService paymentService, HmacService hmacService) {
        this.paymentService = paymentService;
        this.hmacService = hmacService;
    }

    @PostMapping("/webhook")
    @Operation(summary = "Receive payment provider webhook")
    public ResponseEntity<Void> webhook(
            @RequestBody String rawBody,
            @RequestHeader("X-Webhook-Signature") String signature) {

        hmacService.verify(rawBody, signature);

        WebhookRequest request = parseBody(rawBody);
        paymentService.handleWebhook(request);

        return ResponseEntity.ok().build();
    }

    private WebhookRequest parseBody(String rawBody) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(rawBody, WebhookRequest.class);
        } catch (Exception e) {
            throw new com.tomato.common.exception.BadRequestException("Invalid webhook payload");
        }
    }
}
