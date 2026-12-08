package com.kate.neways.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

interface CartItemRepository extends JpaRepository<CartItem, CartItemId> {

    @Query("""
            select i from CartItem i
            join fetch i.variant v
            join fetch v.product p
            where i.id.cartId = :cartId
            order by p.name, v.sku
            """)
    List<CartItem> findByCartId(@Param("cartId") UUID cartId);
}
