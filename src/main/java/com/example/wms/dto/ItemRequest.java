package com.example.wms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ItemRequest(
        @NotBlank @Size(max = 40) String sku,
        @NotBlank String name,
        @NotNull @DecimalMin("0.00") BigDecimal unitPrice) { }
