package com.stockportfolio.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioSummaryResponseDTO {

    private int totalPortfolios;
    private int totalDistinctStocks;
    private BigDecimal totalInvested;
    private BigDecimal currentMarketValue;
    private BigDecimal totalUnrealizedPnL;
    private BigDecimal totalUnrealizedPnLPercentage;
    private HoldingResponseDTO topGainer;
    private HoldingResponseDTO topLoser;
    private Map<String, BigDecimal> sectorAllocation;
}
