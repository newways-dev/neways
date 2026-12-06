package com.kate.neways.catalog.category;

import java.util.UUID;

public record CategoryResponse(UUID id, String name, String slug, UUID parentId) {

    static CategoryResponse from(Category category) {
        Category parent = category.getParent();
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                parent == null ? null : parent.getId());
    }
}
