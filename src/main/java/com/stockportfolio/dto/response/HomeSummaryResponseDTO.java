package com.stockportfolio.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DTO representing complete summary information for the application homepage (US3).
 * <p>
 * Contains:
 * <ul>
 *   <li>Market status information (Exchange, status, index value, change).</li>
 *   <li>Live ticker stocks (NSE Top 50).</li>
 *   <li>Top gaining and losing stocks.</li>
 *   <li>Navigation menu links tailored for user authentication state.</li>
 * </ul>
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeSummaryResponseDTO {

    private String exchange;
    private String marketStatus; // "OPEN" or "CLOSED"
    private BigDecimal nifty50Index;
    private BigDecimal indexChange;
    private BigDecimal indexChangePercent;
    private int totalStocksTracked;
    private List<StockResponseDTO> liveTicker;
    private List<StockResponseDTO> topGainers;
    private List<StockResponseDTO> topLosers;
    private List<Map<String, String>> navigationMenu;
}
