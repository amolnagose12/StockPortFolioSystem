package com.stockportfolio.service.impl;

import com.stockportfolio.dto.response.StockResponseDTO;
import com.stockportfolio.entity.Stock;
import com.stockportfolio.mapper.StockMapper;
import com.stockportfolio.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Background simulation service that emulates real-time NSE stock market price fluctuations.
 * <p>
 * Periodically updates stock prices in the database and broadcasts live price updates
 * to connected WebSocket clients via {@code /topic/ticker} and {@code /topic/stocks}.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockPriceSimulationService {

    private final StockRepository stockRepository;
    private final StockMapper stockMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final Random random = new Random();

    @Value("${app.simulation.enabled:true}")
    private boolean simulationEnabled;

    /**
     * Periodically simulates live market price ticks for NSE Top 50 stocks.
     * Runs every 5 seconds (5000 ms) via Spring {@link Scheduled}.
     * <p>
     * <b>Algorithm Workflow:</b>
     * <ol>
     *   <li>Verifies simulation is enabled in configuration (`app.simulation.enabled: true`).</li>
     *   <li>Pulls all active master stocks from MySQL / H2.</li>
     *   <li>Randomly selects a batch of 5 to 15 stocks to simulate per tick.</li>
     *   <li>Calculates random price change between -1.5% and +1.5% using formula:
     *       {@code newPrice = currentPrice * (1.0 + (percentageChange / 100.0))}</li>
     *   <li>Dynamically updates dayHigh, dayLow, and adds incremental simulated trading volume.</li>
     *   <li>Saves updated batch to database in a single {@code saveAll} transaction.</li>
     *   <li>Pushes live updated DTO payload across STOMP WebSocket topics {@code /topic/ticker} and {@code /topic/stocks}.</li>
     * </ol>
     * </p>
     */
    @Scheduled(fixedRateString = "${app.simulation.interval-ms:5000}")
    @Transactional
    public void simulateLiveMarketTick() {
        /*
         * 1. Check if simulation is disabled via application.yml / environment variable
         */
        if (!simulationEnabled) {
            return;
        }

        /*
         * 2. Query all master stocks from database
         */
        List<Stock> stocks = stockRepository.findAll();
        if (stocks.isEmpty()) {
            return;
        }

        /*
         * 3. Randomly select between 5 and 15 stocks to simulate realistic market liquidity
         */
        int updateCount = Math.min(stocks.size(), 5 + random.nextInt(10));
        for (int i = 0; i < updateCount; i++) {
            Stock stock = stocks.get(random.nextInt(stocks.size()));

            BigDecimal currentPrice = stock.getCurrentPrice();
            if (currentPrice == null || currentPrice.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            /*
             * 4. Compute percentage variance in range [-1.50%, +1.50%]
             *    multiplier = 1.0 + (delta / 100)
             */
            double percentageChange = (random.nextDouble() * 3.0) - 1.5;
            BigDecimal multiplier = BigDecimal.valueOf(1.0 + (percentageChange / 100.0));
            BigDecimal newPrice = currentPrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

            stock.setCurrentPrice(newPrice);

            /*
             * 5. Adjust dayHigh and dayLow bounds if breached
             */
            if (stock.getDayHigh() == null || newPrice.compareTo(stock.getDayHigh()) > 0) {
                stock.setDayHigh(newPrice);
            }
            if (stock.getDayLow() == null || newPrice.compareTo(stock.getDayLow()) < 0) {
                stock.setDayLow(newPrice);
            }

            /*
             * 6. Increment simulated trading volume
             */
            long additionalVolume = 1000 + random.nextInt(50000);
            stock.setVolume(stock.getVolume() != null ? stock.getVolume() + additionalVolume : additionalVolume);
        }

        /*
         * 7. Persist price changes in batch
         */
        stockRepository.saveAll(stocks);

        /*
         * 8. Convert to DTOs and broadcast over WebSocket simple message broker
         */
        List<StockResponseDTO> updatedTickers = stocks.stream()
                .limit(50)
                .map(stockMapper::toStockResponse)
                .collect(Collectors.toList());

        try {
            messagingTemplate.convertAndSend("/topic/ticker", updatedTickers);
            messagingTemplate.convertAndSend("/topic/stocks", updatedTickers);
        } catch (Exception e) {
            log.debug("WebSocket broadcast skipped or client not connected: {}", e.getMessage());
        }
    }
}
