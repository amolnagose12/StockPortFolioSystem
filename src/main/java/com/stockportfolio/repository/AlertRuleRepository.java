package com.stockportfolio.repository;

import com.stockportfolio.entity.AlertRule;
import com.stockportfolio.entity.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    List<AlertRule> findByUserId(Long userId);

    Optional<AlertRule> findByIdAndUserId(Long id, Long userId);

    List<AlertRule> findByStockSymbolIgnoreCaseAndStatus(String symbol, AlertStatus status);

    List<AlertRule> findByStatus(AlertStatus status);

    @Query("SELECT a FROM AlertRule a JOIN FETCH a.stock JOIN FETCH a.user WHERE a.status = :status")
    List<AlertRule> findAllActiveWithStockAndUser(@Param("status") AlertStatus status);

    @Query("SELECT a FROM AlertRule a JOIN FETCH a.stock JOIN FETCH a.user WHERE LOWER(a.stock.symbol) = LOWER(:symbol) AND a.status = :status")
    List<AlertRule> findActiveByStockSymbol(@Param("symbol") String symbol, @Param("status") AlertStatus status);
}
