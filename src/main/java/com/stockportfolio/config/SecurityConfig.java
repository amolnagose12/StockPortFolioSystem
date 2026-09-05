package com.stockportfolio.config;

import com.stockportfolio.service.impl.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security central configuration class.
 * <p>
 * Configures:
 * <ul>
 *   <li>Stateless JWT session management (no HTTP session cookies).</li>
 *   <li>Public endpoints (auth, homepage, stocks lookup/ticker, swagger, websocket).</li>
 *   <li>Protected authenticated endpoints.</li>
 *   <li>BCrypt password encoder.</li>
 *   <li>CORS policies for web clients.</li>
 *   <li>HTTP firewall rules allowing URL normalization and double slashes.</li>
 *   <li>JWT Authentication filter insertion in the filter chain.</li>
 * </ul>
 * </p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

    /**
     * Configures the main HTTP security filter chain.
     *
     * @param http {@link HttpSecurity} builder
     * @return built {@link SecurityFilterChain}
     * @throws Exception on configuration error
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        /*
         * 1. Enable standard CORS handling and disable CSRF (stateless JWT architecture)
         * 2. Disable frame options to allow H2 Console in development
         * 3. Set SessionCreationPolicy to STATELESS
         * 4. Define route-level authorization rules:
         *    - Publicly accessible: /api/v1/auth/**, /api/v1/home/**, /api/v1/stocks/**, /api/v1/stocks, /v3/api-docs/**, /swagger-ui/**, /ws-stock/**
         *    - Protected: Admin operations (e.g. POST /api/v1/stocks handled via @PreAuthorize("hasRole('ADMIN')"))
         *    - All other requests require valid JWT Bearer authentication
         * 5. Register DaoAuthenticationProvider and JwtAuthenticationFilter
         */
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/api/v1/home/**",
                                "/api/v1/stocks/**",
                                "/api/v1/stocks",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/h2-console/**",
                                "/ws-stock/**"
                        ).permitAll()
//                        .requestMatchers(HttpMethod.GET, "/api/v1/stocks/**", "/api/v1/stocks").permitAll()
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configures HTTP firewall allowing URL normalization and double slashes (e.g. //api/v1/stocks/search).
     *
     * @return {@link HttpFirewall}
     */
    @Bean
    public HttpFirewall httpFirewall() {
        /*
         * Allow URL normalization and prevent 403 Forbidden / RequestRejectedException
         * on requests containing multiple consecutive slashes or encoded characters.
         */
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        firewall.setAllowUrlEncodedSlash(true);
        firewall.setAllowUrlEncodedDoubleSlash(true);
        firewall.setAllowUrlEncodedPercent(true);
        firewall.setAllowSemicolon(true);
        firewall.setAllowBackSlash(true);
        return firewall;
    }

    /**
     * Registers the customized {@link HttpFirewall} with WebSecurity.
     *
     * @return {@link WebSecurityCustomizer}
     */
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> web.httpFirewall(httpFirewall());
    }

    /**
     * Configures the DAO authentication provider backed by {@link CustomUserDetailsService} and {@link BCryptPasswordEncoder}.
     *
     * @return {@link AuthenticationProvider}
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        /*
         * Connects CustomUserDetailsService and BCrypt password encoder
         */
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Exposes the {@link AuthenticationManager} bean from Spring Security configuration.
     *
     * @param config authentication configuration
     * @return {@link AuthenticationManager}
     * @throws Exception on error
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Password encoder bean using BCrypt hashing algorithm with default strength (10 rounds).
     *
     * @return {@link PasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * CORS configuration bean permitting all cross-origin requests for REST and WebSocket endpoints.
     *
     * @return {@link CorsConfigurationSource}
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        /*
         * Configures allowed origins, HTTP methods, headers, and credentials for frontends
         */
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
