package com.tomato.dispatch;

import com.tomato.order.Order;
import com.tomato.rider.Rider;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "rider_offers")
public class RiderOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rider_id", nullable = false)
    private Rider rider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OfferStatus offerStatus = OfferStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public RiderOffer() {}

    public RiderOffer(Order order, Rider rider, LocalDateTime expiresAt) {
        this.order = order;
        this.rider = rider;
        this.expiresAt = expiresAt;
    }

    public UUID getId() { return id; }
    public Order getOrder() { return order; }
    public Rider getRider() { return rider; }
    public OfferStatus getOfferStatus() { return offerStatus; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setOfferStatus(OfferStatus status) { this.offerStatus = status; }
}
