package com.example.shop.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateOrderRequest(
        @NotBlank @Email String customerEmail,
        @NotBlank @Size(min = 5, max = 200) String shippingAddress,
        @NotEmpty List<@NotNull @Valid OrderItemRequest> items,
        String timestamp
) {
}
