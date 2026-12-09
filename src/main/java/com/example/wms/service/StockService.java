package com.example.wms.service;

import com.example.wms.domain.Item;
import com.example.wms.domain.StockLevel;
import com.example.wms.domain.Warehouse;
import com.example.wms.dto.StockLevelResponse;
import com.example.wms.dto.StockMoveRequest;
import com.example.wms.dto.StockTotal;
import com.example.wms.repo.ItemRepository;
import com.example.wms.repo.StockLevelRepository;
import com.example.wms.repo.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class StockService {

    private final ItemRepository items;
    private final WarehouseRepository warehouses;
    private final StockLevelRepository stock;

    public StockService(ItemRepository items, WarehouseRepository warehouses, StockLevelRepository stock) {
        this.items = items;
        this.warehouses = warehouses;
        this.stock = stock;
    }

    @Transactional
    public StockLevelResponse receive(StockMoveRequest req) {
        Item item = items.findBySku(req.sku())
                .orElseThrow(() -> new NotFoundException("No item with SKU " + req.sku()));
        Warehouse wh = warehouses.findByCode(req.warehouseCode())
                .orElseThrow(() -> new NotFoundException("No warehouse " + req.warehouseCode()));
        StockLevel level = stock.findByItemSkuAndWarehouseCode(req.sku(), req.warehouseCode())
                .orElseGet(() -> stock.save(new StockLevel(item, wh, 0)));
        level.add(req.quantity());
        return StockLevelResponse.from(level);
    }

    @Transactional
    public StockLevelResponse pick(StockMoveRequest req) {
        StockLevel level = stock.findByItemSkuAndWarehouseCode(req.sku(), req.warehouseCode())
                .orElseThrow(() -> new NotFoundException(
                        "No stock of " + req.sku() + " in " + req.warehouseCode()));
        level.remove(req.quantity());           // throws InsufficientStockException -> rollback
        return StockLevelResponse.from(level);
    }

    @Transactional(readOnly = true)
    public List<StockLevelResponse> inWarehouse(String code) {
        return stock.findStockInWarehouse(code).stream().map(StockLevelResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<StockTotal> totals() {
        return stock.totalsBySku();
    }
}
