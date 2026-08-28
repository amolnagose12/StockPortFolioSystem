package com.stockportfolio.dto.request;

import com.stockportfolio.entity.AlertChannel;
import com.stockportfolio.entity.ConditionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertRuleRequestDTO {

    @NotBlank(message = "Stock symbol is required")
    private String symbol;

    @NotNull(message = "Condition type is required")
    private ConditionType conditionType;

    @NotNull(message = "Target price / percentage is required")
    @DecimalMin(value = "0.0001", message = "Target value must be greater than 0")
    private BigDecimal targetPrice;

    private AlertChannel channel;
}
