package com.kate.neways.catalog.stock;

import com.kate.neways.catalog.category.Category;
import com.kate.neways.catalog.product.Product;
import com.kate.neways.catalog.product.ProductVariant;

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

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class StockApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EntityManager entityManager;

    @Test
    void returnsStockPerVariantAndLocation() throws Exception {
        Category camping = new Category("Camping", "camping", null);
        entityManager.persist(camping);
        Product backpack = new Product(camping, "Trail 40", "Northpeak", "A 40 litre trekking backpack.");
        entityManager.persist(backpack);
        ProductVariant medium = new ProductVariant(backpack, "TRAIL40-M-GRN", "M", "green");
        ProductVariant large = new ProductVariant(backpack, "TRAIL40-L-GRN", "L", "green");
        entityManager.persist(medium);
        entityManager.persist(large);
        Location hamburg = new Location("HAM", "Neways Hamburg", "DE", "Hafenstrasse 1", "Hamburg", "20457", "Europe/Berlin");
        Location denver = new Location("DEN", "Neways Denver", "US", "Larimer Street 5", "Denver", "80202", "America/Denver");
        entityManager.persist(hamburg);
        entityManager.persist(denver);
        entityManager.persist(new Stock(medium, hamburg, 5));
        entityManager.persist(new Stock(medium, denver, 3));
        entityManager.flush();

        mockMvc.perform(get("/api/products/{id}/stock", backpack.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].sku").value("TRAIL40-L-GRN"))
                .andExpect(jsonPath("$[0].locations.length()").value(0))
                .andExpect(jsonPath("$[1].sku").value("TRAIL40-M-GRN"))
                .andExpect(jsonPath("$[1].locations.length()").value(2))
                .andExpect(jsonPath("$[1].locations[0].locationCode").value("DEN"))
                .andExpect(jsonPath("$[1].locations[0].quantity").value(3))
                .andExpect(jsonPath("$[1].locations[1].locationCode").value("HAM"))
                .andExpect(jsonPath("$[1].locations[1].quantity").value(5));
    }

    @Test
    void returns404ForUnknownProduct() throws Exception {
        UUID unknown = UUID.fromString("018f0000-0000-7000-8000-000000000000");

        mockMvc.perform(get("/api/products/{id}/stock", unknown))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
