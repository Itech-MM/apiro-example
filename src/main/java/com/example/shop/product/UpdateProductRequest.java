package com.example.shop.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateProductRequest(
        @NotBlank
        @Size(min = 2, max = 120)
        String name,
        @NotBlank
        @Size(min = 2, max = 60)
        String category,
        @NotNull
        @DecimalMin("0.01")
        BigDecimal price,
        @Min(0)
        @Max(100000)
        int stock
) {
}
