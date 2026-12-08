package com.kate.neways.cart;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cart")
@EntityListeners(AuditingEntityListener.class)
class Cart {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    // The secret the visitor keeps in a cookie. Random on purpose: the id is time-based and partly guessable.
    @Column(nullable = false, updatable = false)
    private UUID token;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;

    protected Cart() {
    }

    static Cart newGuestCart() {
        Cart cart = new Cart();
        cart.token = UUID.randomUUID();
        return cart;
    }

    /** Marks the cart as used, so old abandoned carts can be told apart later. */
    void touch() {
        updatedAt = Instant.now();
    }

    UUID getId() {
        return id;
    }

    UUID getToken() {
        return token;
    }
}
