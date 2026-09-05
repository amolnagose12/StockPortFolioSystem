package com.stockportfolio.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility component for generating, signing, parsing, and validating JSON Web Tokens (JWT).
 * <p>
 * Supports:
 * <ul>
 *   <li><b>Access Token generation</b>: Short-lived token embedding username and role authorities.</li>
 *   <li><b>Refresh Token generation</b>: Long-lived token for session renewal.</li>
 *   <li><b>Signature verification</b>: HMAC-SHA key signing and claim extraction.</li>
 * </ul>
 * </p>
 */
@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-token-expiration-ms:86400000}")
    private long accessTokenExpirationMs; // Default: 24 hours (86400000 ms)

    @Value("${app.jwt.refresh-token-expiration-ms:604800000}")
    private long refreshTokenExpirationMs; // Default: 7 days (604800000 ms)

    /**
     * Decodes the Base64 secret key to derive the HMAC-SHA signing key.
     *
     * @return SecretKey HMAC-SHA key
     */
    private SecretKey getSigningKey() {
        /*
         * Decodes base64 secret configured in .env and builds HMAC-SHA SecretKey
         */
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generates a signed JWT Access Token from an authenticated Spring Security principal.
     *
     * @param authentication the authenticated token
     * @return compact URL-safe JWT string
     */
    public String generateAccessToken(Authentication authentication) {
        /*
         * Extracts UserDetails and authorities from Authentication principal
         */
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        List<String> roles = userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return generateAccessTokenFromUsername(userPrincipal.getUsername(), roles);
    }

    /**
     * Generates a signed JWT Access Token from a username and role list.
     *
     * @param username the subject username
     * @param roles the assigned user roles
     * @return compact URL-safe JWT string
     */
    public String generateAccessTokenFromUsername(String username, List<String> roles) {
        /*
         * 1. Calculate issuance timestamp and expiration window (current time + 24 hours)
         */
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpirationMs);

        /*
         * 2. Build JWT with subject, roles claim, token_type claim, and sign with HMAC-SHA key
         */
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .claim("token_type", "access")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Generates a signed JWT Refresh Token from an authenticated Spring Security principal.
     *
     * @param authentication the authenticated token
     * @return compact URL-safe Refresh JWT string
     */
    public String generateRefreshToken(Authentication authentication) {
        /*
         * Extract principal username and generate refresh token
         */
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        return generateRefreshTokenFromUsername(userPrincipal.getUsername());
    }

    /**
     * Generates a signed JWT Refresh Token from a username.
     *
     * @param username the subject username
     * @return compact URL-safe Refresh JWT string
     */
    public String generateRefreshTokenFromUsername(String username) {
        /*
         * 1. Calculate long-lived expiration timestamp (current time + 7 days)
         */
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshTokenExpirationMs);

        /*
         * 2. Build and sign Refresh JWT
         */
        return Jwts.builder()
                .subject(username)
                .claim("token_type", "refresh")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extracts the subject username from a valid JWT token.
     *
     * @param token the JWT string
     * @return the extracted username
     */
    public String getUsernameFromToken(String token) {
        /*
         * Parse signed claims and extract the subject (username)
         */
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    /**
     * Validates whether a given token is structurally valid, signed with our key, and not expired.
     *
     * @param authToken the JWT string to validate
     * @return {@code true} if valid, {@code false} otherwise
     */
    public boolean validateToken(String authToken) {
        /*
         * Parse token with signing key: returns true if signature matches and token is not expired
         */
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        }
        return false;
    }

    public long getAccessTokenExpirationMs() {
        return accessTokenExpirationMs;
    }

    public long getRefreshTokenExpirationMs() {
        return refreshTokenExpirationMs;
    }
}
