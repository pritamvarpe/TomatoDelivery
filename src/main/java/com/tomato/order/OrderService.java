package com.tomato.order;

import com.tomato.common.exception.NotFoundException;
import com.tomato.customer.Customer;
import com.tomato.customer.CustomerRepository;
import com.tomato.payment.PaymentService;
import com.tomato.restaurant.Restaurant;
import com.tomato.restaurant.RestaurantRepository;
import com.tomato.user.User;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final IdempotencyService idempotencyService;
    private final PaymentService paymentService;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        RestaurantRepository restaurantRepository,
                        IdempotencyService idempotencyService,
                        @Lazy PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.idempotencyService = idempotencyService;
        this.paymentService = paymentService;
    }

    @Transactional
    public OrderResponse placeOrder(User user, PlaceOrderRequest request, String idempotencyKey) {
        Customer customer = customerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));

        if (idempotencyKey != null) {
            // Check Redis cache first
            var cached = idempotencyService.get(idempotencyKey);
            if (cached.isPresent()) return cached.get();
            // Fallback to DB
            var existing = orderRepository.findByCustomerAndIdempotencyKey(customer, idempotencyKey);
            if (existing.isPresent()) return OrderResponse.from(existing.get());
        }

        Restaurant restaurant = restaurantRepository.findById(request.restaurantId())
                .orElseThrow(() -> new NotFoundException("Restaurant not found"));

        BigDecimal total = request.items().stream()
                .map(i -> i.unitPrice().multiply(BigDecimal.valueOf(i.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order(customer, restaurant, total,
                request.deliveryLatitude(), request.deliveryLongitude(), idempotencyKey);

        request.items().forEach(i ->
                order.getItems().add(new OrderItem(order, i.name(), i.quantity(), i.unitPrice())));

        orderRepository.save(order);
        paymentService.createPendingPayment(order);

        OrderResponse response = OrderResponse.from(order);
        if (idempotencyKey != null) idempotencyService.store(idempotencyKey, response);

        return response;
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID orderId) {
        return OrderResponse.from(findById(orderId));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(User user) {
        Customer customer = customerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException("Customer profile not found"));
        return orderRepository.findByCustomerOrderByCreatedAtDesc(customer)
                .stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderId, OrderStatus newStatus) {
        Order order = findById(orderId);
        OrderStateMachine.validate(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        return OrderResponse.from(order);
    }

    Order findById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));
    }
}
