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

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository,
                          OrderService orderService,
                          RabbitTemplate rabbitTemplate) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public Payment createPendingPayment(Order order) {
        return paymentRepository.save(new Payment(order, order.getTotal()));
    }

    @Transactional
    public void handleWebhook(WebhookRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new NotFoundException("Order not found"));

        Payment payment = paymentRepository.findByOrder(order)
                .orElseThrow(() -> new NotFoundException("Payment not found"));

        if ("payment.succeeded".equals(request.eventType())) {
            payment.setPaymentStatus(PaymentStatus.SUCCEEDED);
            payment.setTransactionReference(request.transactionReference());
            orderService.updateStatus(order.getId(), OrderStatus.ACCEPTED);

            // Publish to dispatch queue for rider assignment
            rabbitTemplate.convertAndSend(
                    RabbitConfig.DISPATCH_EXCHANGE,
                    RabbitConfig.DISPATCH_ROUTING_KEY,
                    Map.of("orderId", order.getId().toString())
            );
        } else if ("payment.failed".equals(request.eventType())) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            orderService.updateStatus(order.getId(), OrderStatus.CANCELLED);
        }
    }
}
