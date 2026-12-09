package com.example.wms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record StockMoveRequest(@NotBlank String sku, @NotBlank String warehouseCode, @Positive int quantity) { }
