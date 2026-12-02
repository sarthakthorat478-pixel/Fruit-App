package com.fruitshop.dto;

import com.fruitshop.model.Category;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        String imageUrl,
        boolean active
) {
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription(), c.getImageUrl(), c.isActive());
    }
}
