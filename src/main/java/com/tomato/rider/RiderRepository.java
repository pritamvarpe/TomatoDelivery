package com.tomato.rider;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiderRepository extends JpaRepository<Rider, UUID> {

    Optional<Rider> findByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Rider r WHERE r.id = :id")
    Optional<Rider> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT r FROM Rider r WHERE r.availabilityStatus = 'OFFLINE' " +
           "AND r.lastLocationUpdate IS NOT NULL " +
           "AND r.lastLocationUpdate < :cutoff")
    List<Rider> findStalledRiders(@Param("cutoff") LocalDateTime cutoff);
}
