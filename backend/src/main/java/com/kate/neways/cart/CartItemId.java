package com.kate.neways.cart;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
record CartItemId(UUID cartId, UUID variantId) implements Serializable {
}
