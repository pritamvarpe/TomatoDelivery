package com.tomato.tracking;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Tracking")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping(value = "/{orderId}/track", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Live SSE tracking for an order")
    public SseEmitter trackOrder(@PathVariable UUID orderId) {
        SseEmitter emitter = new SseEmitter(300_000L); // 5 min timeout

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                for (int i = 0; i < 60; i++) { // max 5 minutes (60 x 5s)
                    TrackingResponse tracking = trackingService.getTracking(orderId);
                    emitter.send(SseEmitter.event().data(tracking));

                    // Stop streaming when order is delivered or cancelled
                    var status = tracking.status();
                    if (status != null && (status.name().equals("DELIVERED")
                            || status.name().equals("CANCELLED"))) {
                        emitter.complete();
                        return;
                    }
                    Thread.sleep(5000);
                }
                emitter.complete();
            } catch (IOException | InterruptedException e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }
}
