package com.stockportfolio.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for creating or updating a stock in the master database (US4).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockCreateRequestDTO {

    @NotBlank(message = "Stock symbol is required")
    private String symbol;

    @NotBlank(message = "Company name is required")
    private String companyName;

    private String exchange;

    private String sector;

    @NotNull(message = "Current price is required")
    @DecimalMin(value = "0.0001", message = "Price must be greater than 0")
    private BigDecimal currentPrice;

    private BigDecimal previousClose;

    private BigDecimal dayHigh;

    private BigDecimal dayLow;

    private Long volume;
}
