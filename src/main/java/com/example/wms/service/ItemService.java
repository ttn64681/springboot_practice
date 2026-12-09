package com.example.wms.service;

import com.example.wms.domain.Item;
import com.example.wms.dto.ItemRequest;
import com.example.wms.dto.ItemResponse;
import com.example.wms.repo.ItemRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {

    private final ItemRepository items;

    public ItemService(ItemRepository items) {      // constructor injection
        this.items = items;
    }

    @Transactional(readOnly = true)
    public Page<ItemResponse> search(String text, Pageable pageable) {
        return items.findByNameContainingIgnoreCase(text, pageable).map(ItemResponse::from);
    }

    @Cacheable(value = "itemsBySku", key = "#sku")
    @Transactional(readOnly = true)
    public ItemResponse getBySku(String sku) {
        return items.findBySku(sku)
                .map(ItemResponse::from)
                .orElseThrow(() -> new NotFoundException("No item with SKU " + sku));
    }

    @Transactional
    public ItemResponse create(ItemRequest req) {
        if (items.existsBySku(req.sku())) {
            throw new ConflictException("SKU " + req.sku() + " already exists");
        }
        Item saved = items.save(new Item(req.sku(), req.name(), req.unitPrice()));
        return ItemResponse.from(saved);
    }

    @CacheEvict(value = "itemsBySku", key = "#sku")
    @Transactional
    public ItemResponse update(String sku, ItemRequest req) {
        Item item = items.findBySku(sku)
                .orElseThrow(() -> new NotFoundException("No item with SKU " + sku));
        item.rename(req.name());
        item.reprice(req.unitPrice());
        return ItemResponse.from(item);          // no save() needed: dirty checking writes the UPDATE at commit
    }
}
