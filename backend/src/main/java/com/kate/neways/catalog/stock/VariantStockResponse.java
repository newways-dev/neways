package com.kate.neways.catalog.stock;

import java.util.List;
import java.util.UUID;

public record VariantStockResponse(
        UUID variantId,
        String sku,
        List<LocationQuantity> locations) {

    public record LocationQuantity(String locationCode, String locationName, int quantity) {
    }
}
