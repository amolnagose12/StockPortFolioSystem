package com.stockportfolio.controller;

import com.stockportfolio.config.JwtAuthenticationFilter;
import com.stockportfolio.dto.response.HomeSummaryResponseDTO;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HomeController.class)
@org.springframework.context.annotation.Import({com.stockportfolio.config.MessageConfig.class, com.stockportfolio.util.MessageUtil.class})
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("US3: Home Controller REST API Tests")
class HomeControllerTest {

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
    @DisplayName("US3: GET /api/v1/home - Returns 200 OK with complete homepage summary")
    void testGetHomeSummary() throws Exception {
        StockResponseDTO stock = StockResponseDTO.builder()
                .symbol("RELIANCE")
                .companyName("Reliance Industries Ltd.")
                .currentPrice(new BigDecimal("2975.50"))
                .priceChange(new BigDecimal("25.50"))
                .priceChangePercent(new BigDecimal("0.86"))
                .build();

        HomeSummaryResponseDTO homeSummary = HomeSummaryResponseDTO.builder()
                .exchange("NSE (National Stock Exchange of India)")
                .marketStatus("OPEN")
                .nifty50Index(new BigDecimal("24642.80"))
                .indexChange(new BigDecimal("142.30"))
                .indexChangePercent(new BigDecimal("0.58"))
                .totalStocksTracked(50)
                .liveTicker(List.of(stock))
                .topGainers(List.of(stock))
                .topLosers(List.of())
                .navigationMenu(List.of(
                        Map.of("label", "Home", "path", "/"),
                        Map.of("label", "Register", "path", "/register"),
                        Map.of("label", "Login", "path", "/login")
                ))
                .build();

        when(IStockService.getHomeSummary(any())).thenReturn(homeSummary);

        mockMvc.perform(get("/api/v1/home")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Homepage summary fetched successfully"))
                .andExpect(jsonPath("$.data.exchange").value("NSE (National Stock Exchange of India)"))
                .andExpect(jsonPath("$.data.marketStatus").value("OPEN"))
                .andExpect(jsonPath("$.data.totalStocksTracked").value(50))
                .andExpect(jsonPath("$.data.liveTicker[0].symbol").value("RELIANCE"))
                .andExpect(jsonPath("$.data.navigationMenu[1].label").value("Register"));
    }
}
