package com.fruitshop.dto;

import java.util.List;

public record AuthResponse(
        String token,
        Long id,
        String fullName,
        String username,
        String email,
        List<String> roles
) {
}
