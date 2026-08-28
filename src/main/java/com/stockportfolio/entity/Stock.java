package com.stockportfolio.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stocks", indexes = {
        @Index(name = "idx_stock_symbol", columnList = "symbol", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String symbol;

    @Column(nullable = false, length = 100)
    private String companyName;

    @Column(length = 50)
    private String exchange; // e.g., NASDAQ, NYSE, NSE, BSE

    @Column(length = 50)
    private String sector; // e.g., Technology, Finance, Healthcare

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal currentPrice;

    @Column(precision = 12, scale = 4)
    private BigDecimal previousClose;

    @Column(precision = 12, scale = 4)
    private BigDecimal dayHigh;

    @Column(precision = 12, scale = 4)
    private BigDecimal dayLow;

    private Long volume;

    @UpdateTimestamp
    private LocalDateTime lastUpdated;
}
