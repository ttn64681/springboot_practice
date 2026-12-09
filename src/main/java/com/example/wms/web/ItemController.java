package com.example.wms.web;

import com.example.wms.dto.ItemRequest;
import com.example.wms.dto.ItemResponse;
import com.example.wms.dto.PageResponse;
import com.example.wms.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // GET /api/items?q=pallet&page=0&size=20&sort=sku,asc
    @GetMapping
    public PageResponse<ItemResponse> search(@RequestParam(defaultValue = "") String q,
                                             @PageableDefault(size = 20, sort = "sku") Pageable pageable) {
        return PageResponse.from(itemService.search(q, pageable));
    }

    // GET /api/items/SKU-100
    @GetMapping("/{sku}")
    public ItemResponse get(@PathVariable String sku) {
        return itemService.getBySku(sku);
    }

    // POST /api/items  -> 201 Created + Location header
    @PostMapping
    public ResponseEntity<ItemResponse> create(@Valid @RequestBody ItemRequest req) {
        ItemResponse created = itemService.create(req);
        return ResponseEntity.created(URI.create("/api/items/" + created.sku())).body(created);
    }

    // PUT /api/items/SKU-100
    @PutMapping("/{sku}")
    public ItemResponse update(@PathVariable String sku, @Valid @RequestBody ItemRequest req) {
        return itemService.update(sku, req);
    }
}
