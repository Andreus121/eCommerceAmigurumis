package com.rincongurumi.backend.dto;

import com.rincongurumi.backend.enums.SaleMode;
import jakarta.validation.constraints.NotNull;

public record ProductModeRequest(
        @NotNull(message = "La modalidad de venta es obligatoria")
        SaleMode saleMode
) {}
