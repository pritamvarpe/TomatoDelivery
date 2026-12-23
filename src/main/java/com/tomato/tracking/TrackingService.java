package com.tomato.tracking;

import com.tomato.common.exception.NotFoundException;
import com.tomato.order.Order;
import com.tomato.order.OrderRepository;
import com.tomato.rider.RiderLocationService;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TrackingService {

    private static final double AVG_SPEED_KMH = 30.0;

    private final OrderRepository orderRepository;
    private final RedisTemplate<String, String> redisTemplate;

    public TrackingService(OrderRepository orderRepository,
                           RedisTemplate<String, String> redisTemplate) {
        this.orderRepository = orderRepository;
        this.redisTemplate = redisTemplate;
    }

    public TrackingResponse getTracking(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (order.getRider() == null) {
            return new TrackingResponse(orderId, order.getStatus(), null, null, null);
        }

        String riderId = order.getRider().getId().toString();

        // Get rider position from Redis GEO
        List<Point> positions = redisTemplate.opsForGeo()
                .position(RiderLocationService.GEO_KEY, riderId);

        if (positions == null || positions.isEmpty() || positions.get(0) == null) {
            return new TrackingResponse(orderId, order.getStatus(), null, null, null);
        }

        Point pos = positions.get(0);
        double riderLat = pos.getY();
        double riderLng = pos.getX();

        // Distance from rider to delivery point
        var results = redisTemplate.opsForGeo().search(
                RiderLocationService.GEO_KEY,
                GeoReference.fromCoordinate(new Point(order.getDeliveryLongitude(), order.getDeliveryLatitude())),
                new Distance(500, Metrics.KILOMETERS),
                RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs().includeDistance());

        double distanceKm = 1.0; // default fallback
        if (results != null) {
            distanceKm = results.getContent().stream()
                    .filter(r -> r.getContent().getName().equals(riderId))
                    .findFirst()
                    .map(r -> r.getDistance().getValue())
                    .orElse(1.0);
        }

        int etaMinutes = (int) Math.ceil((distanceKm / AVG_SPEED_KMH) * 60);

        return new TrackingResponse(orderId, order.getStatus(), riderLat, riderLng, etaMinutes);
    }
}
