package com.example.shop;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ShopApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    void productsRequireBearerToken() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginReturnsAccessToken() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "demo", "password", "demo123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void productAndOrderLifecycle() throws Exception {
        String authorization = bearer();

        String productBody = mockMvc.perform(post("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "sku", "SKU-TEST-1",
                                "name", "Test Keyboard",
                                "category", "peripherals",
                                "price", 25.50,
                                "stock", 10))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String productId = objectMapper.readTree(productBody).get("id").asText();

        mockMvc.perform(get("/api/products/{id}", productId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-TEST-1"));

        String orderBody = mockMvc.perform(post("/api/orders")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "customerEmail", "buyer@example.com",
                                "shippingAddress", "12 Example Street",
                                "items", List.of(Map.of("productId", productId, "quantity", 2))))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.totalAmount").value(51.0))
                .andReturn().getResponse().getContentAsString();
        String orderId = objectMapper.readTree(orderBody).get("id").asText();

        mockMvc.perform(patch("/api/orders/{id}/cancel", orderId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(patch("/api/orders/{id}/cancel", orderId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidProductReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "sku", "bad sku",
                                "name", "Broken",
                                "category", "peripherals",
                                "price", 0,
                                "stock", 1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.sku").exists())
                .andExpect(jsonPath("$.fieldErrors.price").exists());
    }

    @Test
    void manifestIsTokenProtectedAndExcludesInternalEndpoints() throws Exception {
        mockMvc.perform(get("/apiro/manifest"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/apiro/manifest").header("X-Apiro-Token", "dev-apiro-token"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/health")))
                .andExpect(content().string(not(containsString("/internal/ping"))));
    }

    @Test
    void summaryReflectsFilters() throws Exception {
        mockMvc.perform(get("/api/products/summary")
                        .param("maxPrice", "45")
                        .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filters.maxPrice").value(45))
                .andExpect(jsonPath("$.items[?(@.price > 45)]").isEmpty());
    }

    private String bearer() throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", "demo", "password", "demo123"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + objectMapper.readTree(body).get("accessToken").asText();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
