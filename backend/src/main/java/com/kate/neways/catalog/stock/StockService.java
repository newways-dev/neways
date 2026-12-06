package com.kate.neways.catalog.stock;

import com.kate.neways.catalog.product.ProductNotFoundException;
import com.kate.neways.catalog.product.ProductRepository;
import com.kate.neways.catalog.product.ProductVariant;
import com.kate.neways.catalog.product.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
class StockService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final StockRepository stockRepository;

    StockService(ProductRepository productRepository,
                 ProductVariantRepository variantRepository,
                 StockRepository stockRepository) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.stockRepository = stockRepository;
    }

    @Transactional(readOnly = true)
    List<VariantStockResponse> findByProduct(UUID productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        List<ProductVariant> variants = variantRepository.findByProductIdIn(List.of(productId));
        if (variants.isEmpty()) {
            return List.of();
        }

        List<UUID> variantIds = variants.stream().map(ProductVariant::getId).toList();
        Map<UUID, List<VariantStockResponse.LocationQuantity>> stockByVariant =
                stockRepository.findByVariantIds(variantIds).stream()
                        .sorted(Comparator.comparing(stock -> stock.getLocation().getCode()))
                        .collect(Collectors.groupingBy(
                                stock -> stock.getId().variantId(),
                                Collectors.mapping(
                                        stock -> new VariantStockResponse.LocationQuantity(
                                                stock.getLocation().getCode(),
                                                stock.getLocation().getName(),
                                                stock.getQuantity()),
                                        Collectors.toList())));

        return variants.stream()
                .sorted(Comparator.comparing(ProductVariant::getSku))
                .map(variant -> new VariantStockResponse(
                        variant.getId(),
                        variant.getSku(),
                        stockByVariant.getOrDefault(variant.getId(), List.of())))
                .toList();
    }
}
