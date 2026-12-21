package com.tomato.auth;

import com.tomato.user.Role;
import java.util.UUID;

public record AuthResponse(String token, UserResponse user) {

    public record UserResponse(UUID id, String name, String email, Role role) {}
}
