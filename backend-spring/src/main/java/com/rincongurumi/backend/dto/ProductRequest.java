package com.rincongurumi.backend.dto;

import com.rincongurumi.backend.enums.SaleMode;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProductRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String name,

        @NotBlank(message = "El slug es obligatorio")
        @Size(max = 170, message = "El slug no puede superar los 170 caracteres")
        String slug,

        List<String> tags,

        String description,

        @NotNull(message = "El precio es obligatorio")
        @Min(value = 1, message = "El precio debe ser mayor a 0")
        Integer priceCLP,

        @NotNull(message = "La modalidad de venta es obligatoria")
        SaleMode saleMode,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stockQuantity,

        Boolean allowBackorder,

        @Min(value = 1, message = "La altura debe ser mayor a 0")
        Integer heightCm,

        @Size(max = 20, message = "El código de caja no puede superar los 20 caracteres")
        String boxPresetCode,

        @NotBlank(message = "La URL de imagen es obligatoria")
        String imageUrl,

        Boolean active
) {}
