package com.tomato.dispatch;

import com.tomato.order.Order;
import com.tomato.rider.Rider;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "rider_assignments")
public class RiderAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rider_id", nullable = false)
    private Rider rider;

    @Column(nullable = false, updatable = false)
    private LocalDateTime assignedAt = LocalDateTime.now();

    public RiderAssignment() {}

    public RiderAssignment(Order order, Rider rider) {
        this.order = order;
        this.rider = rider;
    }

    public UUID getId() { return id; }
    public Order getOrder() { return order; }
    public Rider getRider() { return rider; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
}
