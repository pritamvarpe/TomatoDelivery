package com.tomato.payment;

import com.tomato.common.exception.NotFoundException;
import com.tomato.config.RabbitConfig;
import com.tomato.order.Order;
import com.tomato.order.OrderRepository;
import com.tomato.order.OrderService;
import com.tomato.order.OrderStatus;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final RabbitTemplate rabbitTemplate;
    private final WebhookEventRepository webhookEventRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository,
                          OrderService orderService,
                          RabbitTemplate rabbitTemplate,
                          WebhookEventRepository webhookEventRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.rabbitTemplate = rabbitTemplate;
        this.webhookEventRepository = webhookEventRepository;
    }

    @Transactional
    public Payment createPendingPayment(Order order) {
        return paymentRepository.save(new Payment(order, order.getTotal()));
    }

    @Transactional
    public void handleWebhook(WebhookRequest request) {
        // Replay protection — skip already processed events
        if (webhookEventRepository.existsByEventId(request.eventId())) return;

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new NotFoundException("Order not found"));

        Payment payment = paymentRepository.findByOrder(order)
                .orElseThrow(() -> new NotFoundException("Payment not found"));

        String status;
        if ("payment.succeeded".equals(request.eventType())) {
            payment.setPaymentStatus(PaymentStatus.SUCCEEDED);
            payment.setTransactionReference(request.transactionReference());
            orderService.updateStatus(order.getId(), OrderStatus.ACCEPTED);
            rabbitTemplate.convertAndSend(
                    RabbitConfig.DISPATCH_EXCHANGE,
                    RabbitConfig.DISPATCH_ROUTING_KEY,
                    Map.of("orderId", order.getId().toString())
            );
            status = "PROCESSED";
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            orderService.updateStatus(order.getId(), OrderStatus.CANCELLED);
            status = "FAILED";
        }

        webhookEventRepository.save(new WebhookEvent(request.eventId(), request.eventType(), status));
    }
}
