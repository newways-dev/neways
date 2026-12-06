package com.kate.neways.catalog.product;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record VariantResponse(
        UUID id,
        String sku,
        String size,
        String color,
        Map<String, BigDecimal> prices) {
}
