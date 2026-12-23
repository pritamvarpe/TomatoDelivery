package com.tomato.rider;

import com.tomato.common.exception.NotFoundException;
import com.tomato.user.User;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RiderLocationService {

    public static final String GEO_KEY = "riders:geo";

    private final RiderRepository riderRepository;
    private final RedisTemplate<String, String> redisTemplate;

    public RiderLocationService(RiderRepository riderRepository,
                                RedisTemplate<String, String> redisTemplate) {
        this.riderRepository = riderRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public void updateLocation(User user, LocationRequest request) {
        Rider rider = riderRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException("Rider profile not found"));

        // Store in Redis GEO index
        redisTemplate.opsForGeo().add(GEO_KEY,
                new Point(request.longitude(), request.latitude()),
                rider.getId().toString());

        // Mark rider available and update timestamp
        rider.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        rider.setLastLocationUpdate(LocalDateTime.now());
    }

    public List<String> findNearbyRiderIds(double latitude, double longitude, double radiusKm) {
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redisTemplate.opsForGeo()
                .search(GEO_KEY,
                        GeoReference.fromCoordinate(new Point(longitude, latitude)),
                        new Distance(radiusKm, Metrics.KILOMETERS),
                        RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs()
                                .includeDistance()
                                .sortAscending()
                                .limit(10));

        if (results == null) return List.of();
        return results.getContent().stream()
                .map(r -> r.getContent().getName())
                .toList();
    }
}
