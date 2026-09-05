package com.stockportfolio.service;

import com.stockportfolio.dto.request.StockCreateRequestDTO;
import com.stockportfolio.dto.response.HomeSummaryResponseDTO;
import com.stockportfolio.dto.response.StockResponseDTO;

import java.util.List;

/**
 * Service interface for stock market operations, live ticker feeds, and homepage summary (US3, US4).
 */
public interface IStockService {

    /**
     * Retrieves the list of NSE Top 50 stocks for display in the live horizontal ticker (US3).
     *
     * @return list of {@link StockResponseDTO} objects
     */
    List<StockResponseDTO> getTop50Stocks();

    /**
     * Retrieves current live stock ticker data with price fluctuations.
     *
     * @return list of {@link StockResponseDTO} objects
     */
    List<StockResponseDTO> getLiveTicker();

    /**
     * Generates a complete homepage summary including market status, index values,
     * top gainers/losers, ticker items, and navigation menus (US3).
     *
     * @param username the currently authenticated user's username or null if unauthenticated
     * @return {@link HomeSummaryResponseDTO}
     */
    HomeSummaryResponseDTO getHomeSummary(String username);

    /**
     * Retrieves stock details by ticker symbol (US4).
     *
     * @param symbol the stock symbol (e.g. RELIANCE, TCS)
     * @return {@link StockResponseDTO}
     */
    StockResponseDTO getStockBySymbol(String symbol);

    /**
     * Searches stocks by symbol or company name for autocomplete lookups (US4).
     *
     * @param query search keyword
     * @return matching list of {@link StockResponseDTO}
     */
    List<StockResponseDTO> searchStocks(String query);

    /**
     * Retrieves all master stocks available in the system.
     *
     * @return list of {@link StockResponseDTO}
     */
    List<StockResponseDTO> getAllStocks();

    /**
     * Creates or updates a stock entry in the master database.
     *
     * @param request the stock creation request DTO
     * @return {@link StockResponseDTO}
     */
    StockResponseDTO createOrUpdateStock(StockCreateRequestDTO request);

    /**
     * Retrieves top gaining stocks sorted by percentage change descending.
     *
     * @param limit maximum number of gainers to return
     * @return list of {@link StockResponseDTO}
     */
    List<StockResponseDTO> getTopGainers(int limit);

    /**
     * Retrieves top losing stocks sorted by percentage change ascending.
     *
     * @param limit maximum number of losers to return
     * @return list of {@link StockResponseDTO}
     */
    List<StockResponseDTO> getTopLosers(int limit);
}
