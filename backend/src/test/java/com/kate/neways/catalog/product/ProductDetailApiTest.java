package com.kate.neways.catalog.product;

import com.kate.neways.catalog.category.Category;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class ProductDetailApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EntityManager entityManager;

    @Test
    void returnsProductWithDescriptionVariantsAndPrices() throws Exception {
        Category camping = new Category("Camping", "camping", null);
        entityManager.persist(camping);
        Currency euro = entityManager.find(Currency.class, "EUR");
        Product backpack = new Product(camping, "Trail 40", "Northpeak", "A 40 litre trekking backpack.");
        entityManager.persist(backpack);
        ProductVariant medium = new ProductVariant(backpack, "TRAIL40-M-GRN", "M", "green");
        entityManager.persist(medium);
        entityManager.persist(new VariantPrice(medium, euro, new BigDecimal("129.90")));
        entityManager.flush();

        mockMvc.perform(get("/api/products/{id}", backpack.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Trail 40"))
                .andExpect(jsonPath("$.description").value("A 40 litre trekking backpack."))
                .andExpect(jsonPath("$.categorySlug").value("camping"))
                .andExpect(jsonPath("$.variants.length()").value(1))
                .andExpect(jsonPath("$.variants[0].sku").value("TRAIL40-M-GRN"))
                .andExpect(jsonPath("$.variants[0].prices.EUR").value(129.90));
    }

    @Test
    void returnsProblemDetailWith404ForUnknownProduct() throws Exception {
        UUID unknown = UUID.fromString("018f0000-0000-7000-8000-000000000000");

        mockMvc.perform(get("/api/products/{id}", unknown))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Product not found: " + unknown));
    }
}
