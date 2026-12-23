package com.tomato.dispatch;

import com.tomato.order.Order;
import com.tomato.rider.Rider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiderOfferRepository extends JpaRepository<RiderOffer, UUID> {

    Optional<RiderOffer> findByOrderAndOfferStatus(Order order, OfferStatus status);

    @Query("SELECT o.rider.id FROM RiderOffer o WHERE o.order = :order " +
           "AND o.offerStatus IN ('DECLINED', 'EXPIRED')")
    List<UUID> findExcludedRiderIds(@Param("order") Order order);

    @Query("SELECT o FROM RiderOffer o WHERE o.offerStatus = 'PENDING' " +
           "AND o.expiresAt < :now")
    List<RiderOffer> findExpiredOffers(@Param("now") LocalDateTime now);

    Optional<RiderOffer> findByIdAndRider(UUID id, Rider rider);
}
