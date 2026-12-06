package com.kate.neways.catalog.product;

import com.kate.neways.catalog.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/products")
class ProductController {

    private final ProductService productService;

    ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    PageResponse<ProductResponse> list(@PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return productService.findPage(pageable);
    }

    @GetMapping("/{id}")
    ProductDetailResponse get(@PathVariable UUID id) {
        return productService.findById(id);
    }
}
