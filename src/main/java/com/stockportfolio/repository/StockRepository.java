package com.stockportfolio.repository;

import com.stockportfolio.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link Stock} entity operations.
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findBySymbolIgnoreCase(String symbol);

    boolean existsBySymbolIgnoreCase(String symbol);

    @Query("SELECT s FROM Stock s WHERE LOWER(s.symbol) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(s.companyName) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Stock> searchStocks(@Param("query") String query);

    List<Stock> findBySectorIgnoreCase(String sector);

    List<Stock> findByExchangeIgnoreCase(String exchange);

    List<Stock> findAllByOrderBySymbolAsc();

    List<Stock> findBySymbolInIgnoreCase(Collection<String> symbols);
}
