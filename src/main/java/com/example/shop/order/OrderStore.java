package com.example.shop.order;

import com.example.shop.error.ConflictException;
import com.example.shop.error.ResourceNotFoundException;
import com.example.shop.product.Product;
import com.example.shop.product.ProductStore;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class OrderStore {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1000);
    private final ProductStore productStore;

    public OrderStore(ProductStore productStore) {
        this.productStore = productStore;
    }

    public List<Order> list(OrderStatus status) {
        return orders.values().stream()
                .filter(order -> status == null || order.status() == status)
                .sorted(Comparator.<Order>comparingInt(order -> order.id().length()).thenComparing(Order::id))
                .toList();
    }

    public Order get(String id) {
        Order found = orders.get(id);
        if (found == null) {
            throw new ResourceNotFoundException("Order not found: " + id);
        }
        return found;
    }

    public Order create(CreateOrderRequest request) {
        List<OrderItem> items = request.items().stream()
                .map(this::toOrderItem)
                .toList();
        BigDecimal totalAmount = items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String id = "ord-" + idCounter.incrementAndGet();
        Order order = new Order(
                id,
                request.customerEmail(),
                request.shippingAddress(),
                OrderStatus.CONFIRMED,
                items,
                totalAmount,
                Instant.now()
        );
        orders.put(id, order);
        return order;
    }

    public Order cancel(String id) {
        get(id);
        return orders.compute(id, (key, current) -> {
            if (current.status() == OrderStatus.CANCELLED) {
                throw new ConflictException("Order already cancelled: " + key);
            }
            return new Order(
                    current.id(),
                    current.customerEmail(),
                    current.shippingAddress(),
                    OrderStatus.CANCELLED,
                    current.items(),
                    current.totalAmount(),
                    current.createdAt()
            );
        });
    }

    private OrderItem toOrderItem(OrderItemRequest item) {
        Product product = productStore.get(item.productId());
        BigDecimal lineTotal = product.price().multiply(BigDecimal.valueOf(item.quantity()));
        return new OrderItem(product.id(), product.name(), item.quantity(), product.price(), lineTotal);
    }
}
