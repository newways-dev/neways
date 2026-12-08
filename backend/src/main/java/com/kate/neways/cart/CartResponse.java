package com.kate.neways.cart;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CartResponse(List<Item> items) {

    public record Item(
            UUID variantId,
            String sku,
            String productName,
            String size,
            String color,
            int quantity,
            Map<String, BigDecimal> unitPrices) {
    }
}
