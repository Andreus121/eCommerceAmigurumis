package com.rincongurumi.backend.controller;

import com.rincongurumi.backend.dto.ProductResponse;
import com.rincongurumi.backend.enums.SaleMode;
import com.rincongurumi.backend.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> listProducts(
            @RequestParam(required = false) SaleMode mode,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(productService.listActiveProducts(mode, tag, search));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ProductResponse> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(productService.getActiveBySlug(slug));
    }
}
