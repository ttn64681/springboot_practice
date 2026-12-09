package com.example.wms.dto;

import com.example.wms.domain.StockLevel;

public record StockLevelResponse(String sku, String itemName, String warehouseCode, int quantity) {
    public static StockLevelResponse from(StockLevel s) {
        return new StockLevelResponse(s.getItem().getSku(), s.getItem().getName(),
                                      s.getWarehouse().getCode(), s.getQuantity());
    }
}
