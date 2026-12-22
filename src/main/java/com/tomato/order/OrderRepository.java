package com.tomato.order;

import com.tomato.customer.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Optional<Order> findByCustomerAndIdempotencyKey(Customer customer, String idempotencyKey);
    List<Order> findByCustomerOrderByCreatedAtDesc(Customer customer);
}
