package com.kate.neways.catalog;

import com.kate.neways.catalog.category.Category;
import com.kate.neways.catalog.product.Currency;
import com.kate.neways.catalog.product.Product;
import com.kate.neways.catalog.product.ProductVariant;
import com.kate.neways.catalog.product.VariantPrice;
import com.kate.neways.catalog.product.VariantPriceId;
import com.kate.neways.catalog.stock.Location;
import com.kate.neways.catalog.stock.Stock;
import com.kate.neways.catalog.stock.StockId;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@Transactional
class CatalogMappingTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    EntityManager entityManager;

    @Test
    void savesAndReadsBackPriceAndStockWithCompositeKeys() {
        Category camping = new Category("Camping", "camping", null);
        entityManager.persist(camping);
        Product backpack = new Product(camping, "Trail 40", "Northpeak", "A 40 litre trekking backpack.");
        entityManager.persist(backpack);
        ProductVariant variant = new ProductVariant(backpack, "TRAIL40-M-GRN", "M", "green");
        entityManager.persist(variant);
        Location hamburg = new Location("HAM", "Neways Hamburg", "DE", "Hafenstrasse 1", "Hamburg", "20457", "Europe/Berlin");
        entityManager.persist(hamburg);
        Currency euro = entityManager.find(Currency.class, "EUR");

        VariantPrice price = new VariantPrice(variant, euro, new BigDecimal("129.90"));
        Stock stock = new Stock(variant, hamburg, 5);
        entityManager.persist(price);
        entityManager.persist(stock);
        entityManager.flush();
        entityManager.clear();

        VariantPrice savedPrice = entityManager.find(VariantPrice.class, new VariantPriceId(variant.getId(), "EUR"));
        Stock savedStock = entityManager.find(Stock.class, new StockId(variant.getId(), hamburg.getId()));

        assertThat(savedPrice.getAmount()).isEqualByComparingTo("129.90");
        assertThat(savedStock.getQuantity()).isEqualTo(5);
    }
}
