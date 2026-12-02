package com.fruitshop.dto;

import com.fruitshop.model.Review;
import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long fruitId,
        String userName,
        int rating,
        String comment,
        boolean approved,
        LocalDateTime createdAt
) {
    public static ReviewResponse from(Review r) {
        return new ReviewResponse(
                r.getId(), r.getFruit().getId(), r.getUserName(), r.getRating(),
                r.getComment(), r.isApproved(), r.getCreatedAt());
    }
}
