package com.tomato.rider;

import com.tomato.dispatch.RiderOffer;
import com.tomato.dispatch.RiderOfferService;
import com.tomato.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/riders")
@Tag(name = "Riders")
public class RiderController {

    private final RiderLocationService riderLocationService;
    private final RiderOfferService riderOfferService;

    public RiderController(RiderLocationService riderLocationService,
                           RiderOfferService riderOfferService) {
        this.riderLocationService = riderLocationService;
        this.riderOfferService = riderOfferService;
    }

    @PostMapping("/location")
    @Operation(summary = "Update rider GPS location")
    public ResponseEntity<Void> updateLocation(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody LocationRequest request) {
        riderLocationService.updateLocation(user, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/offers/pending")
    @Operation(summary = "Get current pending offer for rider")
    public RiderOffer getPendingOffer(@AuthenticationPrincipal User user) {
        return riderOfferService.getPendingOffer(user);
    }

    @PostMapping("/offers/{offerId}/accept")
    @Operation(summary = "Accept a rider offer")
    public ResponseEntity<Void> acceptOffer(@PathVariable UUID offerId,
                                            @AuthenticationPrincipal User user) {
        riderOfferService.acceptOffer(offerId, user);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/offers/{offerId}/decline")
    @Operation(summary = "Decline a rider offer")
    public ResponseEntity<Void> declineOffer(@PathVariable UUID offerId,
                                             @AuthenticationPrincipal User user) {
        riderOfferService.declineOffer(offerId, user);
        return ResponseEntity.ok().build();
    }
}
