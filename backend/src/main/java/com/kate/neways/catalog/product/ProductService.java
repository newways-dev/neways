package com.kate.neways.catalog.product;

import com.kate.neways.catalog.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
class ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final VariantPriceRepository priceRepository;

    ProductService(ProductRepository productRepository,
                   ProductVariantRepository variantRepository,
                   VariantPriceRepository priceRepository) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.priceRepository = priceRepository;
    }

    @Transactional(readOnly = true)
    PageResponse<ProductResponse> findPage(Pageable pageable) {
        Page<Product> page = productRepository.findAll(pageable);
        if (page.isEmpty()) {
            return PageResponse.of(page, List.of());
        }

        List<UUID> productIds = page.getContent().stream().map(Product::getId).toList();
        Map<UUID, List<VariantResponse>> variantsByProduct = variantsByProduct(productIds);

        List<ProductResponse> items = page.getContent().stream()
                .map(product -> new ProductResponse(
                        product.getId(),
                        product.getName(),
                        product.getBrand(),
                        product.getCategory().getSlug(),
                        variantsByProduct.getOrDefault(product.getId(), List.of())))
                .toList();

        return PageResponse.of(page, items);
    }

    @Transactional(readOnly = true)
    ProductDetailResponse findById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        List<VariantResponse> variants = variantsByProduct(List.of(id)).getOrDefault(id, List.of());

        return new ProductDetailResponse(
                product.getId(),
                product.getName(),
                product.getBrand(),
                product.getDescription(),
                product.getCategory().getSlug(),
                variants);
    }

    private Map<UUID, List<VariantResponse>> variantsByProduct(List<UUID> productIds) {
        List<ProductVariant> variants = variantRepository.findByProductIdIn(productIds);

        List<UUID> variantIds = variants.stream().map(ProductVariant::getId).toList();
        List<VariantPrice> prices = variantIds.isEmpty() ? List.of() : priceRepository.findByVariantIds(variantIds);

        Map<UUID, Map<String, BigDecimal>> pricesByVariant = prices.stream()
                .collect(Collectors.groupingBy(
                        price -> price.getId().variantId(),
                        Collectors.toMap(
                                price -> price.getId().currencyCode(),
                                VariantPrice::getAmount,
                                (a, b) -> a,
                                TreeMap::new)));

        return variants.stream()
                .sorted(Comparator.comparing(ProductVariant::getSku))
                .collect(Collectors.groupingBy(
                        variant -> variant.getProduct().getId(),
                        Collectors.mapping(
                                variant -> new VariantResponse(
                                        variant.getId(),
                                        variant.getSku(),
                                        variant.getSize(),
                                        variant.getColor(),
                                        pricesByVariant.getOrDefault(variant.getId(), Map.of())),
                                Collectors.toList())));
    }
}
