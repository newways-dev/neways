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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class ProductApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EntityManager entityManager;

    @Test
    void returnsProductsWithVariantsAndPricesPerPage() throws Exception {
        Category camping = new Category("Camping", "camping", null);
        entityManager.persist(camping);
        Currency euro = entityManager.find(Currency.class, "EUR");
        Currency dollar = entityManager.find(Currency.class, "USD");

        Product backpack = new Product(camping, "Trail 40", "Northpeak", "A 40 litre trekking backpack.");
        entityManager.persist(backpack);
        ProductVariant medium = new ProductVariant(backpack, "TRAIL40-M-GRN", "M", "green");
        ProductVariant large = new ProductVariant(backpack, "TRAIL40-L-GRN", "L", "green");
        entityManager.persist(medium);
        entityManager.persist(large);
        entityManager.persist(new VariantPrice(medium, euro, new BigDecimal("129.90")));
        entityManager.persist(new VariantPrice(medium, dollar, new BigDecimal("139.00")));
        entityManager.persist(new VariantPrice(large, euro, new BigDecimal("134.90")));

        Product tent = new Product(camping, "Ridge 2", "Northpeak", "A two person tent.");
        entityManager.persist(tent);
        entityManager.flush();

        mockMvc.perform(get("/api/products").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Ridge 2"))
                .andExpect(jsonPath("$.items[0].variants.length()").value(0));

        mockMvc.perform(get("/api/products").param("size", "1").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].name").value("Trail 40"))
                .andExpect(jsonPath("$.items[0].categorySlug").value("camping"))
                .andExpect(jsonPath("$.items[0].variants.length()").value(2))
                .andExpect(jsonPath("$.items[0].variants[0].sku").value("TRAIL40-L-GRN"))
                .andExpect(jsonPath("$.items[0].variants[0].prices.EUR").value(134.90))
                .andExpect(jsonPath("$.items[0].variants[1].sku").value("TRAIL40-M-GRN"))
                .andExpect(jsonPath("$.items[0].variants[1].prices.EUR").value(129.90))
                .andExpect(jsonPath("$.items[0].variants[1].prices.USD").value(139.00));
    }
}
