package com.stockportfolio.mapper;

import com.stockportfolio.dto.response.StockResponseDTO;
import com.stockportfolio.entity.Stock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StockMapper Unit Tests")
class StockMapperTest {

    private StockMapper stockMapper;

    @BeforeEach
    void setUp() {
        stockMapper = new StockMapper();
    }

    @Test
    @DisplayName("Should map Stock entity to StockResponseDTO with price change calculations")
    void testToStockResponse() {
        LocalDateTime now = LocalDateTime.now();
        Stock stock = Stock.builder()
                .id(1L)
                .symbol("RELIANCE")
                .companyName("Reliance Industries Ltd.")
                .exchange("NSE")
                .sector("Energy")
                .currentPrice(new BigDecimal("3000.00"))
                .previousClose(new BigDecimal("2950.00"))
                .dayHigh(new BigDecimal("3020.00"))
                .dayLow(new BigDecimal("2940.00"))
                .volume(5000000L)
                .lastUpdated(now)
                .build();

        StockResponseDTO response = stockMapper.toStockResponse(stock);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("RELIANCE", response.getSymbol());
        assertEquals("Reliance Industries Ltd.", response.getCompanyName());
        assertEquals("NSE", response.getExchange());
        assertEquals("Energy", response.getSector());
        assertEquals(new BigDecimal("3000.00"), response.getCurrentPrice());
        assertEquals(new BigDecimal("2950.00"), response.getPreviousClose());
        assertEquals(new BigDecimal("50.00"), response.getPriceChange());
        assertEquals(new BigDecimal("1.69"), response.getPriceChangePercent());
    }

    @Test
    @DisplayName("Should return null StockResponseDTO when Stock entity is null")
    void testToStockResponseNull() {
        assertNull(stockMapper.toStockResponse(null));
    }
}
