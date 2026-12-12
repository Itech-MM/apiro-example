package com.example.shop.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Z0-9-]+$", message = "SKU must use uppercase letters, numbers, or hyphens")
        String sku,
        @NotBlank
        @Size(min = 2, max = 120)
        String name,
        @NotBlank
        @Size(min = 2, max = 60)
        String category,
        @NotNull
        @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
        BigDecimal price,
        @Min(0)
        @Max(100000)
        int stock
) {
}
