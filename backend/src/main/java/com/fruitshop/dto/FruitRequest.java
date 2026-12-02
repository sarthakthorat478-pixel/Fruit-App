package com.fruitshop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FruitRequest(
        @NotBlank(message = "Name is required")
        String name,

        String description,

        Long categoryId,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
        BigDecimal pricePerKg,

        @NotNull(message = "Stock quantity is required")
        @DecimalMin(value = "0.0", message = "Stock cannot be negative")
        BigDecimal stockQuantity,

        String originCountry,
        String nutritionalInfo,
        LocalDate expiryDate,
        Boolean active,
        Boolean featured,
        Boolean seasonal,
        Boolean bestSeller,
        List<String> imageUrls
) {
}
