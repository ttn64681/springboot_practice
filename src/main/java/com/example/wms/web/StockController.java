package com.example.wms.web;

import com.example.wms.dto.StockLevelResponse;
import com.example.wms.dto.StockMoveRequest;
import com.example.wms.dto.StockTotal;
import com.example.wms.service.StockService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/receive")                         // ADMIN only (rule in SecurityConfig)
    public StockLevelResponse receive(@Valid @RequestBody StockMoveRequest req) {
        return stockService.receive(req);
    }

    @PostMapping("/pick")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")      // method security, same idea expressed on the method
    public StockLevelResponse pick(@Valid @RequestBody StockMoveRequest req) {
        return stockService.pick(req);
    }

    @GetMapping("/warehouse/{code}")
    public List<StockLevelResponse> inWarehouse(@PathVariable String code) {
        return stockService.inWarehouse(code);
    }

    @GetMapping("/totals")
    public List<StockTotal> totals() {
        return stockService.totals();
    }
}
