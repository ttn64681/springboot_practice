package com.example.wms.dto;

import com.example.wms.domain.Item;
import java.math.BigDecimal;

public record ItemResponse(Long id, String sku, String name, BigDecimal unitPrice) {
    public static ItemResponse from(Item item) {           // static factory, like MovieSummary.fromMovie
        return new ItemResponse(item.getId(), item.getSku(), item.getName(), item.getUnitPrice());
    }
}
