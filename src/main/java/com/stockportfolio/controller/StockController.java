package com.stockportfolio.controller;

import com.stockportfolio.dto.request.StockCreateRequestDTO;
import com.stockportfolio.dto.response.ResponseDTO;
import com.stockportfolio.dto.response.StockResponseDTO;
import com.stockportfolio.service.IStockService;
import com.stockportfolio.util.MessageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for stock market data, NSE Top 50 live ticker, and stock symbol lookup (US3, US4).
 * <p>
 * Implements:
 * <ul>
 *   <li><b>US3: Homepage Live NSE Top 50 Ticker</b> - Public real-time ticker stream with live prices and % changes.</li>
 *   <li><b>US4: Stock Master DB &amp; Ticker Lookup</b> - Autocomplete search and symbol lookup.</li>
 * </ul>
 * Uses {@link MessageUtil} for dynamic response message retrieval from MessageSource.
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/stocks")
@RequiredArgsConstructor
@Tag(name = "Stocks & Live Ticker", description = "Endpoints for NSE Top 50 live scrolling ticker, market data, and stock search (US3, US4)")
public class StockController {

    private final IStockService stockService;
    private final MessageUtil messageUtil;

    /**
     * Retrieves the NSE Top 50 stocks for display in the live horizontal scrolling ticker (US3).
     *
     * @return 200 OK with {@link ResponseDTO} containing list of {@link StockResponseDTO}
     */
    @GetMapping("/top50")
    @Operation(summary = "Get NSE Top 50 Stocks for Live Ticker (US3)", description = "Returns the list of top 50 NSE stocks with real-time prices and percentage changes")
    public ResponseEntity<ResponseDTO<List<StockResponseDTO>>> getTop50Stocks() {
        /*
         * Query the top 50 NSE stocks and return HTTP 200 OK with dynamic message.
         */
        log.info("REST request to get NSE Top 50 stocks for live ticker");
        List<StockResponseDTO> stocks = stockService.getTop50Stocks();
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("stock.top50.fetched.success"), stocks), HttpStatus.OK);
    }

    /**
     * Retrieves live stock ticker data feed (US3).
     *
     * @return 200 OK with {@link ResponseDTO} containing list of {@link StockResponseDTO}
     */
    @GetMapping("/ticker")
    @Operation(summary = "Get Live Scrolling Ticker Feed (US3)", description = "Fetches live ticker prices for real-time market updates")
    public ResponseEntity<ResponseDTO<List<StockResponseDTO>>> getLiveTicker() {
        /*
         * Fetch current ticker data stream and return HTTP 200 OK with dynamic message.
         */
        log.info("REST request to get live ticker data");
        List<StockResponseDTO> ticker = stockService.getLiveTicker();
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("stock.ticker.fetched.success"), ticker), HttpStatus.OK);
    }

    /**
     * Searches stocks by symbol or company name for autocomplete (US4).
     *
     * @param query search keyword (e.g. "REL", "Tata", "INFY")
     * @return 200 OK with matching {@link StockResponseDTO} list
     */
    @GetMapping("/search")
    @Operation(summary = "Search Stocks by Symbol or Name (US4)", description = "Autocomplete search for stocks by symbol or company name")
    public ResponseEntity<ResponseDTO<List<StockResponseDTO>>> searchStocks(@RequestParam(value = "query", required = false, defaultValue = "") String query) {
        /*
         * Execute substring search for autocomplete dropdowns with dynamic message.
         */
        log.info("REST request to search stocks with query: {}", query);
        List<StockResponseDTO> results = stockService.searchStocks(query);
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("stock.search.results.success"), results), HttpStatus.OK);
    }

    /**
     * Retrieves stock details by ticker symbol (US4).
     *
     * @param symbol the stock ticker symbol (e.g. RELIANCE, TCS)
     * @return 200 OK with {@link StockResponseDTO}
     */
    @GetMapping("/{symbol}")
    @Operation(summary = "Get Stock by Symbol (US4)", description = "Returns detailed stock information and current price for a ticker symbol")
    public ResponseEntity<ResponseDTO<StockResponseDTO>> getStockBySymbol(@PathVariable("symbol") String symbol) {
        /*
         * Fetch detailed stock info by symbol or return 404 NOT FOUND via ResourceNotFoundException.
         */
        log.info("REST request to get stock by symbol: {}", symbol);
        StockResponseDTO stock = stockService.getStockBySymbol(symbol);
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("stock.details.fetched.success"), stock), HttpStatus.OK);
    }

    /**
     * Retrieves all master stocks available in the system.
     *
     * @return 200 OK with all {@link StockResponseDTO}
     */
    @GetMapping
    @Operation(summary = "Get All Stocks", description = "Returns all master stocks tracked by the system")
    public ResponseEntity<ResponseDTO<List<StockResponseDTO>>> getAllStocks() {
        /*
         * Fetch all master stocks in system and return HTTP 200 OK with dynamic message.
         */
        log.info("REST request to get all master stocks");
        List<StockResponseDTO> stocks = stockService.getAllStocks();
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("stock.all.fetched.success"), stocks), HttpStatus.OK);
    }

    /**
     * Retrieves top gaining stocks.
     *
     * @param limit maximum results (default: 5)
     * @return 200 OK with list of top gainers
     */
    @GetMapping("/gainers")
    @Operation(summary = "Get Top Gainers", description = "Returns top market gainers sorted by percentage increase")
    public ResponseEntity<ResponseDTO<List<StockResponseDTO>>> getTopGainers(@RequestParam(defaultValue = "5") int limit) {
        /*
         * Fetch top gainers sorted descending by percentage change with dynamic message.
         */
        List<StockResponseDTO> gainers = stockService.getTopGainers(limit);
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("stock.gainers.fetched.success"), gainers), HttpStatus.OK);
    }

    /**
     * Retrieves top losing stocks.
     *
     * @param limit maximum results (default: 5)
     * @return 200 OK with list of top losers
     */
    @GetMapping("/losers")
    @Operation(summary = "Get Top Losers", description = "Returns top market losers sorted by percentage decrease")
    public ResponseEntity<ResponseDTO<List<StockResponseDTO>>> getTopLosers(@RequestParam(defaultValue = "5") int limit) {
        /*
         * Fetch top losers sorted ascending by percentage change with dynamic message.
         */
        List<StockResponseDTO> losers = stockService.getTopLosers(limit);
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("stock.losers.fetched.success"), losers), HttpStatus.OK);
    }

    /**
     * Admin endpoint to create or update a stock in the master database.
     *
     * @param request the stock creation request DTO
     * @return 201 CREATED with {@link StockResponseDTO}
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create or Update Stock (Admin)", description = "Adds a new stock or updates an existing stock entry in the master database")
    public ResponseEntity<ResponseDTO<StockResponseDTO>> createOrUpdateStock(@Valid @RequestBody StockCreateRequestDTO request) {
        /*
         * Create or update stock in master table (restricted to ROLE_ADMIN) with dynamic message.
         */
        log.info("REST request to create or update stock: {}", request.getSymbol());
        StockResponseDTO response = stockService.createOrUpdateStock(request);
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("stock.saved.success"), response), HttpStatus.CREATED);
    }
}
