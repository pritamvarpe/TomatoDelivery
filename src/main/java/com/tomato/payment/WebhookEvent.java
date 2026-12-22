package com.tomato.payment;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "webhook_events")
public class WebhookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String eventId;

    @Column(nullable = false, length = 100)
    private String eventType;

    @Column(nullable = false, length = 20)
    private String processingStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime processedAt = LocalDateTime.now();

    public WebhookEvent() {}

    public WebhookEvent(String eventId, String eventType, String processingStatus) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.processingStatus = processingStatus;
    }

    public UUID getId() { return id; }
    public String getEventId() { return eventId; }
    public String getEventType() { return eventType; }
    public String getProcessingStatus() { return processingStatus; }
    public LocalDateTime getProcessedAt() { return processedAt; }
}
