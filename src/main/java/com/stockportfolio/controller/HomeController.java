package com.stockportfolio.controller;

import com.stockportfolio.dto.response.HomeSummaryResponseDTO;
import com.stockportfolio.dto.response.ResponseDTO;
import com.stockportfolio.service.IStockService;
import com.stockportfolio.util.MessageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for application homepage data and navigation structure (US3).
 * <p>
 * Implements <b>US3: User comes at homepage of the App</b>, returning:
 * <ul>
 *   <li>Live scrolling NSE Top 50 ticker feed.</li>
 *   <li>Market benchmark index (NIFTY 50).</li>
 *   <li>Top 5 market gainers and top 5 market losers.</li>
 *   <li>Contextual navigation menu (Guest vs Authenticated User).</li>
 * </ul>
 * Uses {@link MessageUtil} for dynamic response message retrieval.
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/home")
@RequiredArgsConstructor
@Tag(name = "Homepage", description = "Endpoints for App Homepage, Live Market Summary & Navigation (US3)")
public class HomeController {

    private final IStockService stockService;
    private final MessageUtil messageUtil;

    /**
     * Returns complete homepage data for US3.
     * Accessible by both unauthenticated guests and logged-in users.
     *
     * @param userDetails authenticated principal if logged in, or null if guest
     * @return 200 OK with {@link ResponseDTO} containing {@link HomeSummaryResponseDTO}
     */
    @GetMapping
    @Operation(summary = "Get Homepage Summary & Live Ticker (US3)", description = "Returns market status, NIFTY 50 index, Top 50 live ticker, top movers, and navigation links")
    public ResponseEntity<ResponseDTO<HomeSummaryResponseDTO>> getHomeSummary(@AuthenticationPrincipal UserDetails userDetails) {
        /*
         * Extract authenticated username if principal is present (null if guest user).
         * Builds homepage summary containing NIFTY 50 index, market status, top 5 gainers/losers,
         * live Top 50 ticker, and context-tailored navigation menu items.
         */
        String username = userDetails != null ? userDetails.getUsername() : null;
        log.info("REST request to get homepage summary for user: {}", username != null ? username : "GUEST");
        HomeSummaryResponseDTO summary = stockService.getHomeSummary(username);
        return new ResponseEntity<>(new ResponseDTO<>(messageUtil.getMessage("home.summary.fetched.success"), summary), HttpStatus.OK);
    }
}
