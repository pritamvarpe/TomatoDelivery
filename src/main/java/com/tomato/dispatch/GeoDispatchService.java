package com.tomato.dispatch;

import com.tomato.common.exception.NotFoundException;
import com.tomato.order.Order;
import com.tomato.order.OrderRepository;
import com.tomato.order.OrderService;
import com.tomato.order.OrderStatus;
import com.tomato.rider.AvailabilityStatus;
import com.tomato.rider.Rider;
import com.tomato.rider.RiderLocationService;
import com.tomato.rider.RiderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class GeoDispatchService {

    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;
    private final RiderOfferRepository riderOfferRepository;
    private final RiderLocationService riderLocationService;
    private final OrderService orderService;

    @Value("${app.dispatch.search-radius-km:5.0}")
    private double searchRadiusKm;

    @Value("${app.dispatch.offer-expiry-seconds:30}")
    private int offerExpirySeconds;

    public GeoDispatchService(OrderRepository orderRepository,
                              RiderRepository riderRepository,
                              RiderOfferRepository riderOfferRepository,
                              RiderLocationService riderLocationService,
                              OrderService orderService) {
        this.orderRepository = orderRepository;
        this.riderRepository = riderRepository;
        this.riderOfferRepository = riderOfferRepository;
        this.riderLocationService = riderLocationService;
        this.orderService = orderService;
    }

    @Transactional
    public void dispatch(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        // Get riders already tried for this order
        List<UUID> excludedIds = riderOfferRepository.findExcludedRiderIds(order);

        // Find nearby rider IDs from Redis GEO
        List<String> nearbyIds = riderLocationService.findNearbyRiderIds(
                order.getDeliveryLatitude(), order.getDeliveryLongitude(), searchRadiusKm);

        // Pick first available rider not already tried
        Rider selected = nearbyIds.stream()
                .map(UUID::fromString)
                .filter(id -> !excludedIds.contains(id))
                .map(id -> riderRepository.findByIdForUpdate(id).orElse(null))
                .filter(r -> r != null
                        && r.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE
                        && r.hasCapacity())
                .findFirst()
                .orElse(null);

        if (selected == null) {
            // No rider found — cancel order
            orderService.updateStatus(orderId, OrderStatus.CANCELLED);
            return;
        }

        // Create offer with expiry
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(offerExpirySeconds);
        riderOfferRepository.save(new RiderOffer(order, selected, expiresAt));
    }
}
