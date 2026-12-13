package com.rincongurumi.backend.controller;

import com.rincongurumi.backend.dto.ProductModeRequest;
import com.rincongurumi.backend.dto.ProductRequest;
import com.rincongurumi.backend.dto.ProductResponse;
import com.rincongurumi.backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> listAll() {
        return ResponseEntity.ok(productService.listAllForAdmin());
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request
    ) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @PatchMapping("/{id}/mode")
    public ResponseEntity<ProductResponse> updateSaleMode(
            @PathVariable Long id,
            @Valid @RequestBody ProductModeRequest request
    ) {
        return ResponseEntity.ok(productService.updateSaleMode(id, request.saleMode()));
    }
}
