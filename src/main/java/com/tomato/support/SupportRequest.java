package com.tomato.support;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record SupportRequest(
        @NotBlank String question,
        UUID orderId
) {}
