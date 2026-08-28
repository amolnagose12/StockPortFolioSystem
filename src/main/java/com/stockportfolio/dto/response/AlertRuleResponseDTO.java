package com.stockportfolio.dto.response;

import com.stockportfolio.entity.AlertChannel;
import com.stockportfolio.entity.AlertStatus;
import com.stockportfolio.entity.ConditionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertRuleResponseDTO {

    private Long id;
    private Long stockId;
    private String stockSymbol;
    private String companyName;
    private BigDecimal currentStockPrice;
    private ConditionType conditionType;
    private BigDecimal targetPrice;
    private AlertChannel channel;
    private AlertStatus status;
    private LocalDateTime triggeredAt;
    private LocalDateTime createdAt;
}
