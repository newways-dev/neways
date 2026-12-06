package com.kate.neways.catalog.product;

import java.util.List;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String brand,
        String categorySlug,
        List<VariantResponse> variants) {
}
