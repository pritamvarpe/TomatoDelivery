package com.tomato.rider;

import com.tomato.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/riders")
@Tag(name = "Riders")
public class RiderController {

    private final RiderLocationService riderLocationService;

    public RiderController(RiderLocationService riderLocationService) {
        this.riderLocationService = riderLocationService;
    }

    @PostMapping("/location")
    @Operation(summary = "Update rider GPS location")
    public ResponseEntity<Void> updateLocation(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody LocationRequest request) {
        riderLocationService.updateLocation(user, request);
        return ResponseEntity.ok().build();
    }
}
