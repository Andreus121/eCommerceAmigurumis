package com.rincongurumi.backend.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "box_presets")
public class BoxPreset {

    @Id
    @Column(length = 20)
    private String code;

    @Column(name = "length_cm", nullable = false, precision = 5, scale = 2)
    private BigDecimal lengthCm;

    @Column(name = "width_cm", nullable = false, precision = 5, scale = 2)
    private BigDecimal widthCm;

    @Column(name = "height_cm", nullable = false, precision = 5, scale = 2)
    private BigDecimal heightCm;

    @Column(name = "estimated_weight_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal estimatedWeightKg;

    // ---- Getters & Setters ----

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public BigDecimal getLengthCm() { return lengthCm; }
    public void setLengthCm(BigDecimal lengthCm) { this.lengthCm = lengthCm; }

    public BigDecimal getWidthCm() { return widthCm; }
    public void setWidthCm(BigDecimal widthCm) { this.widthCm = widthCm; }

    public BigDecimal getHeightCm() { return heightCm; }
    public void setHeightCm(BigDecimal heightCm) { this.heightCm = heightCm; }

    public BigDecimal getEstimatedWeightKg() { return estimatedWeightKg; }
    public void setEstimatedWeightKg(BigDecimal estimatedWeightKg) { this.estimatedWeightKg = estimatedWeightKg; }
}
