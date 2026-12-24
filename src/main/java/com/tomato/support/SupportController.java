package com.tomato.support;

import com.tomato.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
@Tag(name = "Support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/chat")
    @Operation(summary = "AI-powered customer support chat")
    public SupportResponse chat(@AuthenticationPrincipal User user,
                                @Valid @RequestBody SupportRequest request) {
        String answer = supportService.chat(user, request);
        return new SupportResponse(answer);
    }
}
