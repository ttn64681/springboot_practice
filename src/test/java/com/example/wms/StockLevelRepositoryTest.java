package com.example.wms;

import com.example.wms.domain.Item;
import com.example.wms.domain.StockLevel;
import com.example.wms.domain.Warehouse;
import com.example.wms.dto.StockTotal;
import com.example.wms.repo.StockLevelRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest                               // only JPA: entities, repositories, an in-memory DB, rollback after each test
class StockLevelRepositoryTest {

    @Autowired TestEntityManager em;
    @Autowired StockLevelRepository repo;

    @Test
    void joinFetchQueryAndTotals() {
        Item a = em.persist(new Item("A-1", "Box", new BigDecimal("1.00")));
        Item b = em.persist(new Item("B-1", "Tape", new BigDecimal("2.00")));
        Warehouse atl = em.persist(new Warehouse("ATL1", "Atlanta"));
        Warehouse dal = em.persist(new Warehouse("DAL1", "Dallas"));
        em.persist(new StockLevel(b, atl, 5));
        em.persist(new StockLevel(a, atl, 7));
        em.persist(new StockLevel(a, dal, 3));
        em.flush();
        em.clear();                         // forget cached entities so the queries really hit the DB

        List<StockLevel> inAtl = repo.findStockInWarehouse("ATL1");
        assertThat(inAtl).extracting(s -> s.getItem().getSku()).containsExactly("A-1", "B-1");

        assertThat(repo.totalsBySku())
            .containsExactly(new StockTotal("A-1", 10L), new StockTotal("B-1", 5L));

        assertThat(repo.findByItemSkuAndWarehouseCode("A-1", "DAL1"))
            .get().extracting(StockLevel::getQuantity).isEqualTo(3);
    }
}
