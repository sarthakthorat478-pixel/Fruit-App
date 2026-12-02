package com.fruitshop.dto;

import com.fruitshop.model.Fruit;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FruitResponse(
        Long id,
        String name,
        String description,
        Long categoryId,
        String categoryName,
        BigDecimal pricePerKg,
        BigDecimal availableQuantity,
        BigDecimal stockQuantity,
        String originCountry,
        String nutritionalInfo,
        LocalDate expiryDate,
        boolean active,
        boolean featured,
        boolean seasonal,
        boolean bestSeller,
        double avgRating,
        int reviewCount,
        long soldCount,
        String primaryImage,
        List<String> images,
        boolean inStock
) {
    public static FruitResponse from(Fruit f) {
        List<String> imgs = f.getImages().stream().map(i -> i.getImageUrl()).toList();
        String primary = f.getImages().stream()
                .filter(i -> i.isPrimaryImage())
                .map(i -> i.getImageUrl())
                .findFirst()
                .orElse(imgs.isEmpty() ? null : imgs.get(0));
        return new FruitResponse(
                f.getId(), f.getName(), f.getDescription(),
                f.getCategory() != null ? f.getCategory().getId() : null,
                f.getCategory() != null ? f.getCategory().getName() : null,
                f.getPricePerKg(), f.getAvailableQuantity(), f.getStockQuantity(),
                f.getOriginCountry(), f.getNutritionalInfo(), f.getExpiryDate(),
                f.isActive(), f.isFeatured(), f.isSeasonal(), f.isBestSeller(),
                f.getAvgRating(), f.getReviewCount(), f.getSoldCount(),
                primary, imgs,
                f.getStockQuantity() != null && f.getStockQuantity().signum() > 0);
    }
}
