package com.rincongurumi.backend.service;

import com.rincongurumi.backend.dto.ProductRequest;
import com.rincongurumi.backend.dto.ProductResponse;
import com.rincongurumi.backend.entity.BoxPreset;
import com.rincongurumi.backend.entity.Product;
import com.rincongurumi.backend.enums.SaleMode;
import com.rincongurumi.backend.repository.BoxPresetRepository;
import com.rincongurumi.backend.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final BoxPresetRepository boxPresetRepository;

    // Constructor
    public ProductService(ProductRepository productRepository, BoxPresetRepository boxPresetRepository) {
        this.productRepository = productRepository;
        this.boxPresetRepository = boxPresetRepository;
    }

    // List active products with optional filtering by sale mode, tag, and search term
    @Transactional(readOnly = true)
    public List<ProductResponse> listActiveProducts(SaleMode mode, String tag, String search) {
        String modeParam = mode != null ? mode.name() : null;
        String tagParam = normalizeBlank(tag);
        String searchParam = normalizeBlank(search);

        return productRepository.findActiveFiltered(modeParam, tagParam, searchParam)
                .stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    // Get active product by slug
    @Transactional(readOnly = true)
    public ProductResponse getActiveBySlug(String slug) {
        Product product = productRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        return ProductResponse.fromEntity(product);
    }

    // List all products for admin
    @Transactional(readOnly = true)
    public List<ProductResponse> listAllForAdmin() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    // Create a new product (only admin)
    @Transactional
    public ProductResponse create(ProductRequest request) {
        String normalizedSlug = request.slug().trim().toLowerCase(); // Normalize the slug to lowercase and trim whitespace
        if (productRepository.existsBySlug(normalizedSlug)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con ese slug");
        }

        Product product = new Product();
        applyRequest(product, request, normalizedSlug);
        return ProductResponse.fromEntity(productRepository.save(product));
    }

    // update an existing product (only admin)
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        String normalizedSlug = request.slug().trim().toLowerCase();
        if (!product.getSlug().equals(normalizedSlug) && productRepository.existsBySlug(normalizedSlug)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con ese slug");
        }

        applyRequest(product, request, normalizedSlug);
        return ProductResponse.fromEntity(productRepository.save(product));
    }

    // update the sale mode of a product, for example change it from "CUSTOM_ORDER" to "READY_STOCK" (only admin) 
    @Transactional
    public ProductResponse updateSaleMode(Long id, SaleMode saleMode) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        product.setSaleMode(saleMode);
        return ProductResponse.fromEntity(productRepository.save(product));
    }

    // Apply the request data to the product
    private void applyRequest(Product product, ProductRequest request, String normalizedSlug) {
        product.setName(request.name().trim());
        product.setSlug(normalizedSlug);
        product.setTags(request.tags());
        product.setDescription(request.description());
        product.setPriceCLP(request.priceCLP());
        product.setSaleMode(request.saleMode());
        product.setStockQuantity(request.stockQuantity());
        product.setAllowBackorder(request.allowBackorder() != null ? request.allowBackorder() : true);
        product.setHeightCm(request.heightCm());
        product.setImageUrl(request.imageUrl().trim());
        product.setActive(request.active() != null ? request.active() : true);

        // Set the box preset if provided, otherwise set it to null
        if (request.boxPresetCode() != null && !request.boxPresetCode().isBlank()) {
            BoxPreset boxPreset = boxPresetRepository.findById(request.boxPresetCode().trim().toUpperCase())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código de caja inválido"));
            product.setBoxPreset(boxPreset);
        } else { // If the box preset code is null or blank, set the box preset to null
            product.setBoxPreset(null);
        }
    }
    
    // Normalize a string value by trimming whitespace and converting blank strings to null
    private String normalizeBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
