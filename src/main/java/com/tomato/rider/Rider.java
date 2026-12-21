package com.tomato.rider;

import com.tomato.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "riders")
public class Rider {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private int capacity = 2;

    @Column(nullable = false)
    private int activeOrderCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.OFFLINE;

    private LocalDateTime lastLocationUpdate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Rider() {}

    public Rider(User user, int capacity) {
        this.user = user;
        this.capacity = capacity;
    }

    public UUID getId() { return id; }
    public User getUser() { return user; }
    public int getCapacity() { return capacity; }
    public int getActiveOrderCount() { return activeOrderCount; }
    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public LocalDateTime getLastLocationUpdate() { return lastLocationUpdate; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setAvailabilityStatus(AvailabilityStatus status) { this.availabilityStatus = status; }
    public void setLastLocationUpdate(LocalDateTime ts) { this.lastLocationUpdate = ts; }
    public void setActiveOrderCount(int count) { this.activeOrderCount = count; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public boolean hasCapacity() {
        return activeOrderCount < capacity;
    }
}
