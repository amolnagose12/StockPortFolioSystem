package com.stockportfolio.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioResponseDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal totalInvested;
    private BigDecimal currentMarketValue;
    private BigDecimal totalPnL;
    private BigDecimal totalPnLPercentage;
    private int holdingsCount;
    private List<HoldingResponseDTO> holdings;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
