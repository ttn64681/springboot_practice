package com.example.wms.domain;

import com.example.wms.service.InsufficientStockException;
import jakarta.persistence.*;

@Entity
@Table(name = "stock_levels",
       uniqueConstraints = @UniqueConstraint(columnNames = {"item_id", "warehouse_id"}))
public class StockLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id")
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Column(nullable = false)
    private int quantity;

    @Version                     // optimistic locking: Hibernate checks this on every UPDATE
    private Long version;

    protected StockLevel() { }

    public StockLevel(Item item, Warehouse warehouse, int quantity) {
        this.item = item;
        this.warehouse = warehouse;
        this.quantity = quantity;
    }

    public void add(int qty) {
        quantity += qty;
    }

    public void remove(int qty) {
        if (qty > quantity) {
            throw new InsufficientStockException(item.getSku(), warehouse.getCode(), quantity, qty);
        }
        quantity -= qty;
    }

    public Long getId() { return id; }
    public Item getItem() { return item; }
    public Warehouse getWarehouse() { return warehouse; }
    public int getQuantity() { return quantity; }
    public Long getVersion() { return version; }
}
