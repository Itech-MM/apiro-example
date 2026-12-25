package com.example.shop.product;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@PreAuthorize("isAuthenticated()")
public class ProductController {

    private final ProductStore productStore;

    public ProductController(ProductStore productStore) {
        this.productStore = productStore;
    }

    @GetMapping
    public List<Product> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestHeader(value = "X-Currency", defaultValue = "USD") String currency,
            @RequestHeader(value = "X-Device-Type", defaultValue = "android") String deviceType
    ) {
        return productStore.list(category, maxPrice);
    }

    @GetMapping("/summary")
    public ProductSummary summary(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal maxPrice
    ) {
        Map<String, Object> filters = new LinkedHashMap<>();
        if (category != null && !category.isBlank()) {
            filters.put("category", category);
        }
        if (maxPrice != null) {
            filters.put("maxPrice", maxPrice);
        }
        List<ProductSummary.Item> items = productStore.list(category, maxPrice).stream()
                .map(product -> new ProductSummary.Item(
                        product.id(), product.name(), product.price(), product.stock()))
                .toList();
        int totalStock = items.stream().mapToInt(ProductSummary.Item::stock).sum();
        return new ProductSummary(filters, items.size(), totalStock, items);
    }

    @Deprecated
    @GetMapping("/legacy")
    public List<Product> legacy() {
        return productStore.list(null, null);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable String id) {
        return productStore.get(id);
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productStore.create(request));
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable String id, @Valid @RequestBody UpdateProductRequest request) {
        return productStore.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        productStore.delete(id);
        return ResponseEntity.noContent().build();
    }
}
