package com.kate.neways.catalog.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface VariantPriceRepository extends JpaRepository<VariantPrice, VariantPriceId> {

    @Query("select vp from VariantPrice vp where vp.id.variantId in :variantIds")
    List<VariantPrice> findByVariantIds(@Param("variantIds") Collection<java.util.UUID> variantIds);
}
