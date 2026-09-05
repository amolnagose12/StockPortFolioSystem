package com.stockportfolio.service;

import com.stockportfolio.dto.response.HomeSummaryResponseDTO;
import com.stockportfolio.dto.response.StockResponseDTO;
import com.stockportfolio.entity.Stock;
import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.mapper.StockMapper;
import com.stockportfolio.repository.StockRepository;
import com.stockportfolio.service.impl.IStockServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("US3 & US4: Stock Service Tests")
class IStockServiceTest {

    @Mock
    private StockRepository stockRepository;

    @Spy
    private StockMapper stockMapper = new StockMapper();

    @InjectMocks
    private IStockServiceImpl stockService;

    private Stock reliance;
    private Stock tcs;

    @BeforeEach
    void setUp() {
        reliance = Stock.builder()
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
                .build();

        tcs = Stock.builder()
                .id(2L)
                .symbol("TCS")
                .companyName("Tata Consultancy Services Ltd.")
                .exchange("NSE")
                .sector("Technology")
                .currentPrice(new BigDecimal("3800.00"))
                .previousClose(new BigDecimal("3850.00"))
                .dayHigh(new BigDecimal("3860.00"))
                .dayLow(new BigDecimal("3790.00"))
                .volume(2000000L)
                .build();
    }

    @Test
    @DisplayName("US3: getTop50Stocks should return mapped stock responses")
    void testGetTop50Stocks() {
        when(stockRepository.findAllByOrderBySymbolAsc()).thenReturn(List.of(reliance, tcs));

        List<StockResponseDTO> result = stockService.getTop50Stocks();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("RELIANCE", result.get(0).getSymbol());
        assertEquals(new BigDecimal("50.00"), result.get(0).getPriceChange());
        assertEquals("TCS", result.get(1).getSymbol());
        assertEquals(new BigDecimal("-50.00"), result.get(1).getPriceChange());
    }

    @Test
    @DisplayName("US3: getHomeSummary for guest user should include guest menus and live ticker")
    void testGetHomeSummaryGuest() {
        when(stockRepository.findAllByOrderBySymbolAsc()).thenReturn(List.of(reliance, tcs));

        HomeSummaryResponseDTO summary = stockService.getHomeSummary(null);

        assertNotNull(summary);
        assertEquals("NSE (National Stock Exchange of India)", summary.getExchange());
        assertEquals("OPEN", summary.getMarketStatus());
        assertEquals(2, summary.getTotalStocksTracked());
        assertEquals(2, summary.getLiveTicker().size());
        assertTrue(summary.getNavigationMenu().stream().anyMatch(m -> "Register".equals(m.get("label"))));
        assertTrue(summary.getNavigationMenu().stream().anyMatch(m -> "Login".equals(m.get("label"))));
    }

    @Test
    @DisplayName("US3: getHomeSummary for authenticated user should include portfolio menus")
    void testGetHomeSummaryAuthenticated() {
        when(stockRepository.findAllByOrderBySymbolAsc()).thenReturn(List.of(reliance, tcs));

        HomeSummaryResponseDTO summary = stockService.getHomeSummary("gunjan_sharma");

        assertNotNull(summary);
        assertTrue(summary.getNavigationMenu().stream().anyMatch(m -> "Portfolio".equals(m.get("label"))));
        assertTrue(summary.getNavigationMenu().stream().anyMatch(m -> "Dashboard".equals(m.get("label"))));
        assertTrue(summary.getNavigationMenu().stream().anyMatch(m -> "Logout".equals(m.get("label"))));
    }

    @Test
    @DisplayName("US4: getStockBySymbol should return stock details when found")
    void testGetStockBySymbolFound() {
        when(stockRepository.findBySymbolIgnoreCase("RELIANCE")).thenReturn(Optional.of(reliance));

        StockResponseDTO response = stockService.getStockBySymbol("RELIANCE");

        assertNotNull(response);
        assertEquals("RELIANCE", response.getSymbol());
        assertEquals("Reliance Industries Ltd.", response.getCompanyName());
    }

    @Test
    @DisplayName("US4: getStockBySymbol should throw ResourceNotFoundException when stock not found")
    void testGetStockBySymbolNotFound() {
        when(stockRepository.findBySymbolIgnoreCase("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> stockService.getStockBySymbol("UNKNOWN"));
    }

    @Test
    @DisplayName("US4: searchStocks should return matching stocks")
    void testSearchStocks() {
        when(stockRepository.searchStocks("rel")).thenReturn(List.of(reliance));

        List<StockResponseDTO> results = stockService.searchStocks("rel");

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("RELIANCE", results.get(0).getSymbol());
    }
}
