package com.kate.neways.catalog.product;

import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record VariantPriceId(
        UUID variantId,
        @JdbcTypeCode(SqlTypes.CHAR) String currencyCode) implements Serializable {
}
