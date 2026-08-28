package com.stockportfolio.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic standard API response wrapper for all REST endpoints in the system.
 * <p>
 * Standard format containing:
 * <ul>
 *   <li><b>message</b>: Human-readable status message (e.g., "User registered successfully", "Validation failed").</li>
 *   <li><b>data</b>: The response payload object of generic type {@code T}, or {@code null} if none.</li>
 * </ul>
 * </p>
 *
 * @param <T> the type of data payload returned in the response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDTO<T> {

    /**
     * Informational response or error description message.
     */
    private String message;

    /**
     * The response payload data.
     */
    private T data;

    /**
     * Constructor for responses containing only a message and null data.
     *
     * @param message description message
     */
    public ResponseDTO(String message) {
        this.message = message;
        this.data = null;
    }
}
