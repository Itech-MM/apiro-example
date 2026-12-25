package com.example.shop.product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductSummary(
        Map<String, Object> filters,
        int count,
        int totalStock,
        List<Item> items
) {

    public record Item(
            String id,
            String name,
            BigDecimal price,
            int stock
    ) {
    }
}
