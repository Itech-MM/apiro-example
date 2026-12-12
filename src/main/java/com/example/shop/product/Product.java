package com.example.shop.product;

import java.math.BigDecimal;
import java.time.Instant;

public record Product(
        String id,
        String sku,
        String name,
        String category,
        BigDecimal price,
        int stock,
        Instant createdAt
) {
}
