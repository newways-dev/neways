package com.kate.neways.catalog.product;

import java.util.List;
import java.util.UUID;

public record ProductDetailResponse(
        UUID id,
        String name,
        String brand,
        String description,
        String categorySlug,
        List<VariantResponse> variants) {
}
