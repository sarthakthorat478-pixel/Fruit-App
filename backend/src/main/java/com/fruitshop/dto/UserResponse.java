package com.fruitshop.dto;

import com.fruitshop.model.Role;
import com.fruitshop.model.User;
import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(
        Long id,
        String fullName,
        String username,
        String email,
        String mobile,
        List<String> roles,
        boolean active,
        boolean blocked,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt
) {
    public static UserResponse from(User u) {
        return new UserResponse(
                u.getId(), u.getFullName(), u.getUsername(), u.getEmail(), u.getMobile(),
                u.getRoles().stream().map(r -> displayRole(r.getName())).sorted().toList(),
                u.isActive(), u.isBlocked(), u.getCreatedAt(), u.getLastLoginAt());
    }

    /** Normalize role names for the client: "ROLE_ADMIN" -> "ADMIN". */
    public static String displayRole(String name) {
        return name != null && name.startsWith("ROLE_") ? name.substring(5) : name;
    }
}
