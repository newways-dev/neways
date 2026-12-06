package com.kate.neways.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface CategoryRepository extends JpaRepository<Category, UUID> {
}
