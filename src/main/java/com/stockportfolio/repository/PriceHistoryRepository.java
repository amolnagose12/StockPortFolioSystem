package com.stockportfolio.repository;

import com.stockportfolio.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    List<PriceHistory> findByStockIdOrderByTimestampDesc(Long stockId);

    List<PriceHistory> findByStockSymbolIgnoreCaseOrderByTimestampDesc(String symbol);
}
