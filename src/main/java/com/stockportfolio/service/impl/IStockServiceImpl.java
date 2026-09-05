package com.stockportfolio.service.impl;

import com.stockportfolio.dto.request.StockCreateRequestDTO;
import com.stockportfolio.dto.response.HomeSummaryResponseDTO;
import com.stockportfolio.dto.response.StockResponseDTO;
import com.stockportfolio.entity.Stock;
import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.mapper.StockMapper;
import com.stockportfolio.repository.StockRepository;
import com.stockportfolio.service.IStockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service implementation class providing business logic for:
 * <ul>
 *   <li><b>US3: Homepage Live NSE Top 50 Ticker</b> - Fetches real-time market ticker stream,
 *       NIFTY 50 benchmark metrics, top movers (gainers/losers), and authentication-aware menus.</li>
 *   <li><b>US4: Stock Master Database &amp; Ticker Lookup</b> - Search by ticker symbol or
 *       company name with case-insensitive autocomplete matching and stock details lookup.</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IStockServiceImpl implements IStockService {

    private final StockRepository stockRepository;
    private final StockMapper stockMapper;
    private final com.stockportfolio.util.MessageUtil messageUtil;

    /**
     * Retrieves the top 50 NSE stocks ordered alphabetically by symbol for display in the live horizontal ticker.
     * <p>
     * <b>Workflow:</b>
     * <ol>
     *   <li>Queries {@link StockRepository#findAllByOrderBySymbolAsc()} from the database.</li>
     *   <li>Restricts the stream to a maximum of 50 items using Java 8 Stream API {@code limit(50)}.</li>
     *   <li>Transforms each {@link Stock} entity to {@link StockResponseDTO} computing current price change and percentages.</li>
     * </ol>
     * </p>
     *
     * @return list of up to 50 {@link StockResponseDTO} objects with live market metrics
     */
    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getTop50Stocks() {
        /*
         * Query all active master stocks ordered by symbol ascending,
         * limit the result to top 50, and convert each entity using StockMapper.
         */
        log.info("Fetching NSE Top 50 stocks for live scrolling ticker");
        List<Stock> stocks = stockRepository.findAllByOrderBySymbolAsc();
        return stocks.stream()
                .limit(50)
                .map(stockMapper::toStockResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves live stock ticker data feed.
     * Alias for {@link #getTop50Stocks()}.
     *
     * @return list of {@link StockResponseDTO} objects
     */
    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getLiveTicker() {
        /*
         * Delegates to getTop50Stocks to provide the real-time ticker stream.
         */
        return getTop50Stocks();
    }

    /**
     * Generates a comprehensive summary of homepage market data and navigation links.
     * <p>
     * <b>Step-by-step logic:</b>
     * <ol>
     *   <li>Fetches all active master stocks and maps to {@link StockResponseDTO}.</li>
     *   <li>Computes an aggregate market index and market change percentage based on tracked stocks.</li>
     *   <li>Sorts and extracts the Top 5 Gainers (highest positive percentage increase).</li>
     *   <li>Sorts and extracts the Top 5 Losers (highest negative percentage decrease).</li>
     *   <li>Builds a dynamic navigation menu corresponding to whether the user is a guest or logged-in.</li>
     * </ol>
     * </p>
     *
     * @param username the logged in user's username, or null / anonymousUser if guest
     * @return {@link HomeSummaryResponseDTO} containing market status, ticker, gainers/losers, and menus
     */
    @Override
    @Transactional(readOnly = true)
    public HomeSummaryResponseDTO getHomeSummary(String username) {
        log.info("Generating homepage summary for user: {}", username != null ? username : "GUEST");

        /*
         * 1. Retrieve all master stocks and convert them into DTO representations
         *    with calculated price differences and percentage changes.
         */
        List<StockResponseDTO> allStockDTOs = stockRepository.findAllByOrderBySymbolAsc().stream()
                .map(stockMapper::toStockResponse)
                .toList();

        /*
         * 2. Compute approximate benchmark index (NIFTY 50) and weighted market movement.
         *    Base index reference is set at 24,500.50.
         */
        BigDecimal niftyIndex = BigDecimal.valueOf(24500.50);
        BigDecimal indexChange = BigDecimal.valueOf(142.30);
        BigDecimal indexChangePercent = BigDecimal.valueOf(0.58);

        if (!allStockDTOs.isEmpty()) {
            double avgChangePercent = allStockDTOs.stream()
                    .map(StockResponseDTO::getPriceChangePercent)
                    .filter(Objects::nonNull)
                    .mapToDouble(BigDecimal::doubleValue)
                    .average()
                    .orElse(0.0);

            indexChangePercent = BigDecimal.valueOf(avgChangePercent).setScale(2, RoundingMode.HALF_UP);
            indexChange = niftyIndex.multiply(indexChangePercent)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        /*
         * 3. Extract Top 5 Market Gainers:
         *    - Filter stocks with positive price change (> 0)
         *    - Sort descending by priceChangePercent
         *    - Limit to top 5 records
         */
        List<StockResponseDTO> topGainers = allStockDTOs.stream()
                .filter(s -> s.getPriceChangePercent() != null && s.getPriceChangePercent().compareTo(BigDecimal.ZERO) > 0)
                .sorted(Comparator.comparing(StockResponseDTO::getPriceChangePercent).reversed())
                .limit(5)
                .collect(Collectors.toList());

        /*
         * 4. Extract Top 5 Market Losers:
         *    - Filter stocks with negative price change (< 0)
         *    - Sort ascending by priceChangePercent (biggest drops first)
         *    - Limit to top 5 records
         */
        List<StockResponseDTO> topLosers = allStockDTOs.stream()
                .filter(s -> s.getPriceChangePercent() != null && s.getPriceChangePercent().compareTo(BigDecimal.ZERO) < 0)
                .sorted(Comparator.comparing(StockResponseDTO::getPriceChangePercent))
                .limit(5)
                .collect(Collectors.toList());

        /*
         * 5. Generate contextual navigation links based on user authentication status:
         *    - Unauthenticated: Home, Live Ticker, Register, Login
         *    - Authenticated: Home, Dashboard, Portfolio, Upload Portfolio, Watchlist, Alerts, Profile, Logout
         */
        List<Map<String, String>> menus = buildNavigationMenu(username);

        /*
         * 6. Construct and return final HomeSummaryResponseDTO wrapper.
         */
        return HomeSummaryResponseDTO.builder()
                .exchange("NSE (National Stock Exchange of India)")
                .marketStatus("OPEN")
                .nifty50Index(niftyIndex.add(indexChange))
                .indexChange(indexChange)
                .indexChangePercent(indexChangePercent)
                .totalStocksTracked(allStockDTOs.size())
                .liveTicker(allStockDTOs.stream().limit(50).collect(Collectors.toList()))
                .topGainers(topGainers)
                .topLosers(topLosers)
                .navigationMenu(menus)
                .build();
    }

    /**
     * Retrieves detailed stock information by ticker symbol.
     *
     * @param symbol the ticker symbol (e.g. RELIANCE, TCS, INFY)
     * @return {@link StockResponseDTO} with real-time price details
     * @throws ResourceNotFoundException if no matching stock exists in the master database
     */
    @Override
    @Transactional(readOnly = true)
    public StockResponseDTO getStockBySymbol(String symbol) {
        /*
         * Look up stock in repository ignoring case (e.g. "reliance" or "RELIANCE").
         * If absent, throw ResourceNotFoundException resulting in HTTP 404 response.
         */
        log.info("Fetching stock details for symbol: {}", symbol);
        Stock stock = stockRepository.findBySymbolIgnoreCase(symbol.trim())
                .orElseThrow(() -> new ResourceNotFoundException(messageUtil.getMessage("stock.not.found.symbol", symbol)));
        return stockMapper.toStockResponse(stock);
    }

    /**
     * Performs an autocomplete search across stock ticker symbols and company names.
     *
     * @param query search query substring (e.g. "Tata", "Rel", "INFY")
     * @return list of matching {@link StockResponseDTO} entries
     */
    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> searchStocks(String query) {
        /*
         * Guard clause: Return empty list if query is null or blank.
         * Otherwise, execute JPQL substring search across symbol and companyName.
         */
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        log.info("Searching stocks with query keyword: {}", query);
        List<Stock> matchingStocks = stockRepository.searchStocks(query.trim());
        return matchingStocks.stream()
                .map(stockMapper::toStockResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all master stocks present in the database.
     *
     * @return list of all {@link StockResponseDTO} records
     */
    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getAllStocks() {
        /*
         * Query all stocks ordered by symbol and convert to DTOs.
         */
        return stockRepository.findAllByOrderBySymbolAsc().stream()
                .map(stockMapper::toStockResponse)
                .collect(Collectors.toList());
    }

    /**
     * Creates a new stock entry or updates an existing master record if the symbol already exists.
     *
     * @param request {@link StockCreateRequestDTO} containing symbol, company name, price, exchange, and sector
     * @return saved {@link StockResponseDTO}
     */
    @Override
    @Transactional
    public StockResponseDTO createOrUpdateStock(StockCreateRequestDTO request) {
        /*
         * Check if stock exists by symbol:
         * - If found: Update existing entity fields.
         * - If not found: Instantiate new Stock entity with uppercase symbol.
         */
        log.info("Creating or updating stock master entry: {}", request.getSymbol());

        Stock stock = stockRepository.findBySymbolIgnoreCase(request.getSymbol().trim())
                .orElseGet(() -> Stock.builder()
                        .symbol(request.getSymbol().trim().toUpperCase())
                        .build());

        stock.setCompanyName(request.getCompanyName().trim());
        stock.setExchange(request.getExchange() != null ? request.getExchange().trim().toUpperCase() : "NSE");
        stock.setSector(request.getSector() != null ? request.getSector().trim() : "General");
        stock.setCurrentPrice(request.getCurrentPrice());
        stock.setPreviousClose(request.getPreviousClose() != null ? request.getPreviousClose() : request.getCurrentPrice());
        stock.setDayHigh(request.getDayHigh() != null ? request.getDayHigh() : request.getCurrentPrice());
        stock.setDayLow(request.getDayLow() != null ? request.getDayLow() : request.getCurrentPrice());
        stock.setVolume(request.getVolume() != null ? request.getVolume() : 100000L);

        Stock savedStock = stockRepository.save(stock);
        return stockMapper.toStockResponse(savedStock);
    }

    /**
     * Retrieves top market gainers sorted by percentage increase descending.
     *
     * @param limit maximum results to return
     * @return list of {@link StockResponseDTO}
     */
    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getTopGainers(int limit) {
        /*
         * Filter stocks with non-null percentage changes and sort descending.
         */
        return stockRepository.findAll().stream()
                .map(stockMapper::toStockResponse)
                .filter(s -> s.getPriceChangePercent() != null)
                .sorted(Comparator.comparing(StockResponseDTO::getPriceChangePercent).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves top market losers sorted by percentage decrease ascending.
     *
     * @param limit maximum results to return
     * @return list of {@link StockResponseDTO}
     */
    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getTopLosers(int limit) {
        /*
         * Filter stocks with non-null percentage changes and sort ascending (biggest drops first).
         */
        return stockRepository.findAll().stream()
                .map(stockMapper::toStockResponse)
                .filter(s -> s.getPriceChangePercent() != null)
                .sorted(Comparator.comparing(StockResponseDTO::getPriceChangePercent))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Helper method to construct the navigation links list tailored to the user's login state.
     *
     * @param username the username or null if unauthenticated
     * @return list of map objects with "label" and "path"
     */
    private List<Map<String, String>> buildNavigationMenu(String username) {
        List<Map<String, String>> menus = new ArrayList<>();
        if (username == null || username.trim().isEmpty() || "anonymousUser".equalsIgnoreCase(username)) {
            /*
             * Unauthenticated Guest User Navigation
             */
            menus.add(Map.of("label", "Home", "path", "/"));
            menus.add(Map.of("label", "Live Ticker", "path", "/ticker"));
            menus.add(Map.of("label", "Register", "path", "/register"));
            menus.add(Map.of("label", "Login", "path", "/login"));
        } else {
            /*
             * Authenticated User Navigation
             */
            menus.add(Map.of("label", "Home", "path", "/"));
            menus.add(Map.of("label", "Dashboard", "path", "/dashboard"));
            menus.add(Map.of("label", "Portfolio", "path", "/portfolio"));
            menus.add(Map.of("label", "Upload Portfolio", "path", "/portfolio/upload"));
            menus.add(Map.of("label", "Watchlist", "path", "/watchlist"));
            menus.add(Map.of("label", "Alerts", "path", "/alerts"));
            menus.add(Map.of("label", "Profile", "path", "/profile"));
            menus.add(Map.of("label", "Logout", "path", "/logout"));
        }
        return menus;
    }
}
