package com.stockportfolio.repository;

import com.stockportfolio.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoldingRepository extends JpaRepository<Holding, Long> {

    List<Holding> findByPortfolioId(Long portfolioId);

    Optional<Holding> findByPortfolioIdAndStockId(Long portfolioId, Long stockId);

    @Query("SELECT h FROM Holding h WHERE h.portfolio.id = :portfolioId AND LOWER(h.stock.symbol) = LOWER(:symbol)")
    Optional<Holding> findByPortfolioIdAndStockSymbol(@Param("portfolioId") Long portfolioId, @Param("symbol") String symbol);

    @Query("SELECT h FROM Holding h WHERE h.portfolio.user.id = :userId")
    List<Holding> findByUserId(@Param("userId") Long userId);
}
