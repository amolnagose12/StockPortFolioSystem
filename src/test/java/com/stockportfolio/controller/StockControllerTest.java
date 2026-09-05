package com.stockportfolio.controller;

import com.stockportfolio.config.JwtAuthenticationFilter;
import com.stockportfolio.dto.response.StockResponseDTO;
import com.stockportfolio.service.impl.CustomUserDetailsService;
import com.stockportfolio.service.IStockService;
import com.stockportfolio.util.JwtTokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StockController.class)
@org.springframework.context.annotation.Import({com.stockportfolio.config.MessageConfig.class, com.stockportfolio.util.MessageUtil.class})
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("US3 & US4: Stock Controller REST API Tests")
class StockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IStockService IStockService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @DisplayName("US3: GET /api/v1/stocks/top50 - Returns 200 OK with NSE Top 50 stocks")
    void testGetTop50Stocks() throws Exception {
        StockResponseDTO stock = StockResponseDTO.builder()
                .id(1L)
                .symbol("RELIANCE")
                .companyName("Reliance Industries Ltd.")
                .exchange("NSE")
                .sector("Energy")
                .currentPrice(new BigDecimal("2975.50"))
                .previousClose(new BigDecimal("2950.00"))
                .priceChange(new BigDecimal("25.50"))
                .priceChangePercent(new BigDecimal("0.86"))
                .build();

        when(IStockService.getTop50Stocks()).thenReturn(List.of(stock));

        mockMvc.perform(get("/api/v1/stocks/top50")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("NSE Top 50 stocks fetched successfully"))
                .andExpect(jsonPath("$.data[0].symbol").value("RELIANCE"))
                .andExpect(jsonPath("$.data[0].currentPrice").value(2975.50))
                .andExpect(jsonPath("$.data[0].priceChange").value(25.50));
    }

    @Test
    @DisplayName("US3: GET /api/v1/stocks/ticker - Returns 200 OK with live scrolling ticker")
    void testGetLiveTicker() throws Exception {
        StockResponseDTO stock = StockResponseDTO.builder()
                .id(2L)
                .symbol("TCS")
                .companyName("Tata Consultancy Services Ltd.")
                .exchange("NSE")
                .sector("Technology")
                .currentPrice(new BigDecimal("3865.00"))
                .previousClose(new BigDecimal("3840.00"))
                .priceChange(new BigDecimal("25.00"))
                .priceChangePercent(new BigDecimal("0.65"))
                .build();

        when(IStockService.getLiveTicker()).thenReturn(List.of(stock));

        mockMvc.perform(get("/api/v1/stocks/ticker")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Live ticker data fetched successfully"))
                .andExpect(jsonPath("$.data[0].symbol").value("TCS"));
    }

    @Test
    @DisplayName("US4: GET /api/v1/stocks/{symbol} - Returns 200 OK with stock details")
    void testGetStockBySymbol() throws Exception {
        StockResponseDTO stock = StockResponseDTO.builder()
                .id(1L)
                .symbol("INFY")
                .companyName("Infosys Ltd.")
                .exchange("NSE")
                .sector("Technology")
                .currentPrice(new BigDecimal("1540.80"))
                .build();

        when(IStockService.getStockBySymbol("INFY")).thenReturn(stock);

        mockMvc.perform(get("/api/v1/stocks/INFY")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Stock details fetched successfully"))
                .andExpect(jsonPath("$.data.symbol").value("INFY"));
    }

    @Test
    @DisplayName("US4: GET /api/v1/stocks/search?query=rel - Returns 200 OK with search results")
    void testSearchStocks() throws Exception {
        StockResponseDTO stock = StockResponseDTO.builder()
                .id(1L)
                .symbol("RELIANCE")
                .companyName("Reliance Industries Ltd.")
                .build();

        when(IStockService.searchStocks("rel")).thenReturn(List.of(stock));

        mockMvc.perform(get("/api/v1/stocks/search")
                        .param("query", "rel")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Stock search results fetched successfully"))
                .andExpect(jsonPath("$.data[0].symbol").value("RELIANCE"));
    }

    @Test
    @DisplayName("US4: GET /api/v1/stocks/search?query=tata - Returns 200 OK with Tata stocks")
    void testSearchStocksTata() throws Exception {
        StockResponseDTO tcs = StockResponseDTO.builder()
                .id(2L)
                .symbol("TCS")
                .companyName("Tata Consultancy Services Ltd.")
                .currentPrice(new BigDecimal("3865.00"))
                .build();

        StockResponseDTO tataMotors = StockResponseDTO.builder()
                .id(15L)
                .symbol("TATAMOTORS")
                .companyName("Tata Motors Ltd.")
                .currentPrice(new BigDecimal("980.50"))
                .build();

        when(IStockService.searchStocks("tata")).thenReturn(List.of(tcs, tataMotors));

        mockMvc.perform(get("/api/v1/stocks/search")
                        .param("query", "tata")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Stock search results fetched successfully"))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].symbol").value("TCS"))
                .andExpect(jsonPath("$.data[1].symbol").value("TATAMOTORS"));
    }
}
