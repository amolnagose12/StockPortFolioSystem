package com.stockportfolio.config;

import com.stockportfolio.service.impl.CustomUserDetailsService;
import com.stockportfolio.util.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * HTTP filter executed once per incoming request to inspect the `Authorization` header,
 * extract and validate JWT tokens, and establish Spring Security authentication context.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;

    /**
     * Intercepts HTTP requests to extract and validate Bearer JWT token.
     * <p>
     * <b>Filter Logic:</b>
     * <ol>
     *   <li>Reads the `Authorization` header from the incoming request.</li>
     *   <li>Extracts the raw JWT substring after `Bearer `.</li>
     *   <li>Validates the token's cryptographic signature and expiration.</li>
     *   <li>Extracts the username and loads user details &amp; granted authorities.</li>
     *   <li>Sets {@link UsernamePasswordAuthenticationToken} in {@link SecurityContextHolder}.</li>
     *   <li>Passes the request along the filter chain.</li>
     * </ol>
     * </p>
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        try {
            /*
             * 1. Extract Bearer token from Authorization HTTP Header
             */
            String jwt = getJwtFromRequest(request);

            /*
             * 2. Validate token and populate Spring Security Context
             */
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                String username = tokenProvider.getUsernameFromToken(jwt);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication in security context: {}", ex.getMessage());
        }

        /*
         * 3. Continue filter chain processing
         */
        filterChain.doFilter(request, response);
    }

    /**
     * Helper method to parse the `Authorization` header value and extract the token.
     *
     * @param request the HTTP request
     * @return raw JWT token string, or null if missing / non-bearer
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
