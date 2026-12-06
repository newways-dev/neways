package com.kate.neways.catalog.product;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "variant_price")
@EntityListeners(AuditingEntityListener.class)
public class VariantPrice {

    @EmbeddedId
    private VariantPriceId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("variantId")
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("currencyCode")
    @JoinColumn(name = "currency_code")
    private Currency currency;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;

    protected VariantPrice() {
    }

    public VariantPrice(ProductVariant variant, Currency currency, BigDecimal amount) {
        this.id = new VariantPriceId(variant.getId(), currency.getCode());
        this.variant = variant;
        this.currency = currency;
        this.amount = amount;
    }

    public VariantPriceId getId() {
        return id;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public Currency getCurrency() {
        return currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
