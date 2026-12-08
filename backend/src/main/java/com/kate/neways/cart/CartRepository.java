package com.kate.neways.cart;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface CartRepository extends JpaRepository<Cart, UUID> {

    Optional<Cart> findByToken(UUID token);
}
