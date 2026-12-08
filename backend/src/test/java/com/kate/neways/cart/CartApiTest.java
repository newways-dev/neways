package com.kate.neways.cart;

import com.kate.neways.catalog.category.Category;
import com.kate.neways.catalog.product.Currency;
import com.kate.neways.catalog.product.Product;
import com.kate.neways.catalog.product.ProductVariant;
import com.kate.neways.catalog.product.VariantPrice;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class CartApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EntityManager entityManager;

    private UUID backpackId;

    @BeforeEach
    void createBackpack() {
        Category camping = new Category("Camping", "camping", null);
        entityManager.persist(camping);
        Product product = new Product(camping, "Trail 40", "Northpeak", "A 40 litre trekking backpack.");
        entityManager.persist(product);
        ProductVariant variant = new ProductVariant(product, "TRAIL40-M-GRN", "M", "green");
        entityManager.persist(variant);
        entityManager.persist(new VariantPrice(variant,
                entityManager.find(Currency.class, "EUR"), new BigDecimal("129.00")));
        entityManager.flush();
        backpackId = variant.getId();
    }

    @Test
    void visitorWithoutCartSeesEmptyCartAndGetsNoCookie() throws Exception {
        mockMvc.perform(get("/api/cart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(cookie().doesNotExist("CART"));
    }

    @Test
    void guestKeepsCartThroughTheCookie() throws Exception {
        Cookie cart = add(null, 1)
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("CART", true))
                .andExpect(jsonPath("$.items[0].productName").value("Trail 40"))
                .andExpect(jsonPath("$.items[0].unitPrices.EUR").value(129.00))
                .andReturn().getResponse().getCookie("CART");
        assertThat(cart).isNotNull();

        add(cart, 2).andExpect(jsonPath("$.items[0].quantity").value(3));

        mockMvc.perform(get("/api/cart").cookie(cart))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(3));
        // Somebody else, without the cookie, does not see it.
        mockMvc.perform(get("/api/cart"))
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void changesQuantityAndRemovesItem() throws Exception {
        Cookie cart = add(null, 1).andReturn().getResponse().getCookie("CART");

        mockMvc.perform(put("/api/cart/items/{id}", backpackId).cookie(cart).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":5}"))
                .andExpect(jsonPath("$.items[0].quantity").value(5));

        mockMvc.perform(delete("/api/cart/items/{id}", backpackId).cookie(cart).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test
    void rejectsBadQuantityAndUnknownVariant() throws Exception {
        add(null, 0)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("quantity"));

        mockMvc.perform(post("/api/cart/items").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"variantId\":\"018f0000-0000-7000-8000-000000000000\",\"quantity\":1}"))
                .andExpect(status().isNotFound())
                .andExpect(cookie().doesNotExist("CART"));

        Cookie cart = add(null, 99).andReturn().getResponse().getCookie("CART");
        add(cart, 1).andExpect(status().isBadRequest());
    }

    private ResultActions add(Cookie cart, int quantity) throws Exception {
        var request = post("/api/cart/items").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"variantId\":\"" + backpackId + "\",\"quantity\":" + quantity + "}");
        if (cart != null) {
            request.cookie(cart);
        }
        return mockMvc.perform(request);
    }
}
