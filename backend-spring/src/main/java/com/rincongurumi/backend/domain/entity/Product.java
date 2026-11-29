package com.rincongurumi.backend.domain.entity;

import com.rincongurumi.backend.domain.enums.SaleMode;
import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 170)
    private String slug;

    // Mapeo del arreglo TEXT[] de PostgreSQL como List<String>
    @Type(ListArrayType.class)
    @Column(columnDefinition = "text[]")
    private List<String> tags;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "price_clp", nullable = false)
    private Integer priceCLP;

    @Enumerated(EnumType.STRING)
    @Column(name = "sale_mode", nullable = false, length = 20)
    private SaleMode saleMode;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Column(name = "allow_backorder", nullable = false)
    private Boolean allowBackorder = true;

    @Column(name = "height_cm")
    private Integer heightCm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "box_preset_code")
    private BoxPreset boxPreset;

    @Column(name = "image_url", nullable = false, columnDefinition = "TEXT")
    private String imageUrl;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ---- Getters & Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getPriceCLP() { return priceCLP; }
    public void setPriceCLP(Integer priceCLP) { this.priceCLP = priceCLP; }

    public SaleMode getSaleMode() { return saleMode; }
    public void setSaleMode(SaleMode saleMode) { this.saleMode = saleMode; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public Boolean getAllowBackorder() { return allowBackorder; }
    public void setAllowBackorder(Boolean allowBackorder) { this.allowBackorder = allowBackorder; }

    public Integer getHeightCm() { return heightCm; }
    public void setHeightCm(Integer heightCm) { this.heightCm = heightCm; }

    public BoxPreset getBoxPreset() { return boxPreset; }
    public void setBoxPreset(BoxPreset boxPreset) { this.boxPreset = boxPreset; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
