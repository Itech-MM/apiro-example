package com.example.shop.product;

import com.example.shop.error.ConflictException;
import com.example.shop.error.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class ProductStore {

    private final Map<String, Product> catalog = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(100);

    public ProductStore() {
        addInitialItem("SKU-001", "Wireless Mouse", "peripherals", new BigDecimal("49.99"), 30);
        addInitialItem("SKU-002", "Laptop Stand", "accessories", new BigDecimal("39.50"), 18);
    }

    private void addInitialItem(String sku, String name, String category, BigDecimal price, int stock) {
        String id = "prod-" + idCounter.incrementAndGet();
        catalog.put(id, new Product(id, sku, name, category, price, stock, Instant.now()));
    }

    public List<Product> list(String category, BigDecimal maxPrice) {
        return catalog.values().stream()
                .filter(item -> category == null || category.isBlank() || item.category().equalsIgnoreCase(category))
                .filter(item -> maxPrice == null || item.price().compareTo(maxPrice) <= 0)
                .sorted(Comparator.comparing(Product::id))
                .toList();
    }

    public Product get(String id) {
        Product found = catalog.get(id);
        if (found == null) {
            throw new ResourceNotFoundException("Product not found: " + id);
        }
        return found;
    }

    public Product create(CreateProductRequest request) {
        boolean duplicateSku = catalog.values().stream()
                .anyMatch(item -> item.sku().equalsIgnoreCase(request.sku()));
        if (duplicateSku) {
            throw new ConflictException("Product SKU already exists: " + request.sku());
        }
        String id = "prod-" + idCounter.incrementAndGet();
        Product entry = new Product(
                id,
                request.sku(),
                request.name(),
                request.category(),
                request.price(),
                request.stock(),
                Instant.now()
        );
        catalog.put(id, entry);
        return entry;
    }

    public Product update(String id, UpdateProductRequest request) {
        Product current = get(id);
        Product next = new Product(
                current.id(),
                current.sku(),
                request.name(),
                request.category(),
                request.price(),
                request.stock(),
                current.createdAt()
        );
        catalog.put(id, next);
        return next;
    }

    public void delete(String id) {
        if (catalog.remove(id) == null) {
            throw new ResourceNotFoundException("Product not found: " + id);
        }
    }
}
