package com.kate.neways.catalog.stock;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

interface StockRepository extends JpaRepository<Stock, StockId> {

    @Query("select s from Stock s join fetch s.location where s.id.variantId in :variantIds")
    List<Stock> findByVariantIds(@Param("variantIds") Collection<UUID> variantIds);
}
