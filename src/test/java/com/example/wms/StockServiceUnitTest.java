package com.example.wms;

import com.example.wms.domain.Item;
import com.example.wms.domain.StockLevel;
import com.example.wms.domain.Warehouse;
import com.example.wms.dto.StockMoveRequest;
import com.example.wms.repo.ItemRepository;
import com.example.wms.repo.StockLevelRepository;
import com.example.wms.repo.WarehouseRepository;
import com.example.wms.service.InsufficientStockException;
import com.example.wms.service.StockService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)        // plain unit test: no Spring at all, runs in milliseconds
class StockServiceUnitTest {

    @Mock ItemRepository items;
    @Mock WarehouseRepository warehouses;
    @Mock StockLevelRepository stock;
    @InjectMocks StockService service;

    @Test
    void pickReducesQuantity() {
        StockLevel level = new StockLevel(new Item("A-1", "Box", BigDecimal.ONE), new Warehouse("ATL1", "Atlanta"), 10);
        when(stock.findByItemSkuAndWarehouseCode("A-1", "ATL1")).thenReturn(Optional.of(level));

        var result = service.pick(new StockMoveRequest("A-1", "ATL1", 4));

        assertThat(result.quantity()).isEqualTo(6);
    }

    @Test
    void pickMoreThanOnHandThrows() {
        StockLevel level = new StockLevel(new Item("A-1", "Box", BigDecimal.ONE), new Warehouse("ATL1", "Atlanta"), 3);
        when(stock.findByItemSkuAndWarehouseCode("A-1", "ATL1")).thenReturn(Optional.of(level));

        assertThatThrownBy(() -> service.pick(new StockMoveRequest("A-1", "ATL1", 5)))
            .isInstanceOf(InsufficientStockException.class)
            .hasMessageContaining("Only 3");
        assertThat(level.getQuantity()).isEqualTo(3);
    }
}
