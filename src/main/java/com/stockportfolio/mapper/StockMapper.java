package com.stockportfolio.mapper;

import com.stockportfolio.dto.response.StockResponseDTO;
import com.stockportfolio.entity.Stock;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Mapper component for converting {@link Stock} entities to {@link StockResponseDTO} objects.
 * <p>
 * Computes derived live market metrics:
 * <ul>
 *   <li><b>Price Change</b>: {@code currentPrice - previousClose}</li>
 *   <li><b>Price Change Percentage</b>: {@code ((currentPrice - previousClose) / previousClose) * 100}</li>
 * </ul>
 * </p>
 */
@Component
public class StockMapper {

    /**
     * Maps a {@link Stock} entity to {@link StockResponseDTO} with computed change metrics.
     * <p>
     * <b>Calculation Logic:</b>
     * <ul>
     *   <li>{@code priceChange = currentPrice - previousClose} rounded to 2 decimal places.</li>
     *   <li>{@code priceChangePercent = (priceChange / previousClose) * 100} with {@link RoundingMode#HALF_UP}.</li>
     * </ul>
     * </p>
     *
     * @param stock the Stock entity
     * @return {@link StockResponseDTO} or {@code null} if input is null
     */
    public StockResponseDTO toStockResponse(Stock stock) {
        /*
         * Guard clause: Null safety check
         */
        if (stock == null) {
            return null;
        }

        BigDecimal currentPrice = stock.getCurrentPrice();
        BigDecimal previousClose = stock.getPreviousClose();

        BigDecimal priceChange = BigDecimal.ZERO;
        BigDecimal priceChangePercent = BigDecimal.ZERO;

        /*
         * Compute price difference and percentage shift if valid previousClose exists
         */
        if (currentPrice != null && previousClose != null && previousClose.compareTo(BigDecimal.ZERO) > 0) {
            priceChange = currentPrice.subtract(previousClose).setScale(2, RoundingMode.HALF_UP);
            priceChangePercent = priceChange
                    .divide(previousClose, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        /*
         * Construct and return mapped StockResponseDTO
         */
        return StockResponseDTO.builder()
                .id(stock.getId())
                .symbol(stock.getSymbol())
                .companyName(stock.getCompanyName())
                .exchange(stock.getExchange() != null ? stock.getExchange() : "NSE")
                .sector(stock.getSector())
                .currentPrice(currentPrice)
                .previousClose(previousClose)
                .dayHigh(stock.getDayHigh())
                .dayLow(stock.getDayLow())
                .volume(stock.getVolume())
                .priceChange(priceChange)
                .priceChangePercent(priceChangePercent)
                .lastUpdated(stock.getLastUpdated())
                .build();
    }
}
