package com.kate.neways.catalog.stock;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record StockId(UUID variantId, UUID locationId) implements Serializable {
}
