package com.tomato.eval;

import com.tomato.common.exception.NotFoundException;
import com.tomato.customer.Customer;
import com.tomato.customer.CustomerRepository;
import com.tomato.dispatch.GeoDispatchService;
import com.tomato.order.Order;
import com.tomato.order.OrderItem;
import com.tomato.order.OrderRepository;
import com.tomato.order.OrderStatus;
import com.tomato.payment.Payment;
import com.tomato.payment.PaymentRepository;
import com.tomato.payment.PaymentStatus;
import com.tomato.restaurant.Restaurant;
import com.tomato.restaurant.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OrderSimulator {

    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final GeoDispatchService geoDispatchService;

    public OrderSimulator(CustomerRepository customerRepository,
                          RestaurantRepository restaurantRepository,
                          OrderRepository orderRepository,
                          PaymentRepository paymentRepository,
                          GeoDispatchService geoDispatchService) {
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.geoDispatchService = geoDispatchService;
    }

    @Transactional
    public SimulatorResponse simulate(UUID customerId, UUID restaurantId,
                                      double lat, double lng) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant not found"));

        // Create order
        Order order = new Order(customer, restaurant, BigDecimal.valueOf(19.99), lat, lng, null);
        order.getItems().add(new OrderItem(order, "Simulated Item", 1, BigDecimal.valueOf(19.99)));
        order.setStatus(OrderStatus.ACCEPTED);
        orderRepository.save(order);

        // Create succeeded payment
        Payment payment = new Payment(order, order.getTotal());
        payment.setPaymentStatus(PaymentStatus.SUCCEEDED);
        payment.setTransactionReference("sim-txn-" + UUID.randomUUID());
        paymentRepository.save(payment);

        // Trigger dispatch
        geoDispatchService.dispatch(order.getId());

        return new SimulatorResponse(order.getId(), order.getStatus(), "Simulation complete");
    }
}
