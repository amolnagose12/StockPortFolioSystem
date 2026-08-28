package com.stockportfolio.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HoldingResponseDTO {

    private Long id;
    private Long stockId;
    private String stockSymbol;
    private String companyName;
    private String sector;
    private Integer quantity;
    private BigDecimal buyPrice;
    private BigDecimal currentPrice;
    private BigDecimal totalInvested;
    private BigDecimal currentMarketValue;
    private BigDecimal unrealizedPnL;
    private BigDecimal unrealizedPnLPercentage;
    private LocalDate buyDate;
    private String notes;
}
