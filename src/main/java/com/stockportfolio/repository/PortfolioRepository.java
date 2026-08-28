package com.stockportfolio.repository;

import com.stockportfolio.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    List<Portfolio> findByUserId(Long userId);

    Optional<Portfolio> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT p FROM Portfolio p LEFT JOIN FETCH p.holdings h LEFT JOIN FETCH h.stock WHERE p.id = :id AND p.user.id = :userId")
    Optional<Portfolio> findByIdAndUserIdWithHoldings(@Param("id") Long id, @Param("userId") Long userId);
}
