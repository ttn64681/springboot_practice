package com.example.wms.repo;

import com.example.wms.domain.StockLevel;
import com.example.wms.dto.StockTotal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface StockLevelRepository extends JpaRepository<StockLevel, Long> {

    // Derived query: Spring walks item.sku and warehouse.code for you
    Optional<StockLevel> findByItemSkuAndWarehouseCode(String sku, String warehouseCode);

    // JPQL with JOIN FETCH: loads stock rows AND their items in one query (no N+1)
    @Query("""
           select s from StockLevel s
           join fetch s.item
           join fetch s.warehouse w
           where w.code = :code
           order by s.item.sku
           """)
    List<StockLevel> findStockInWarehouse(@Param("code") String code);

    // DTO projection: select exactly the columns needed straight into a record
    @Query("""
           select new com.example.wms.dto.StockTotal(s.item.sku, sum(s.quantity))
           from StockLevel s
           group by s.item.sku
           order by s.item.sku
           """)
    List<StockTotal> totalsBySku();
}
