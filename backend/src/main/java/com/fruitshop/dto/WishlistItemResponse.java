package com.fruitshop.dto;

import com.fruitshop.model.FruitImage;
import com.fruitshop.model.WishlistItem;
import java.math.BigDecimal;

public record WishlistItemResponse(
        Long id,
        Long fruitId,
        String name,
        String imageUrl,
        BigDecimal pricePerKg,
        BigDecimal stockQuantity
) {
    public static WishlistItemResponse from(WishlistItem w) {
        var fruit = w.getFruit();
        String img = fruit.getImages().stream()
                .filter(FruitImage::isPrimaryImage).map(FruitImage::getImageUrl).findFirst()
                .orElse(fruit.getImages().isEmpty() ? null : fruit.getImages().get(0).getImageUrl());
        return new WishlistItemResponse(
                w.getId(), fruit.getId(), fruit.getName(), img,
                fruit.getPricePerKg(), fruit.getStockQuantity());
    }
}
