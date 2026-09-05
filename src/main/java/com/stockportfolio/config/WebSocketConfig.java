package com.stockportfolio.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket and STOMP message broker configuration.
 * <p>
 * Enables real-time pub/sub communication for:
 * <ul>
 *   <li><b>US3: Live Ticker streaming</b> &mdash; broadcast on {@code /topic/ticker} and {@code /topic/stocks}.</li>
 *   <li><b>US9: Real-time portfolio monitoring</b> &mdash; user specific alerts on {@code /user/queue/alerts}.</li>
 * </ul>
 * </p>
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configures the message broker routes and destination prefixes.
     *
     * @param config the broker registry
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        /*
         * 1. Simple in-memory message broker prefixes for broadcast & queues
         */
        config.enableSimpleBroker("/topic", "/queue", "/user");

        /*
         * 2. Prefix for messages originating from client STOMP frames to @MessageMapping controllers
         */
        config.setApplicationDestinationPrefixes("/app");

        /*
         * 3. Prefix for user-specific point-to-point messaging
         */
        config.setUserDestinationPrefix("/user");
    }

    /**
     * Registers STOMP WebSocket connection endpoints.
     *
     * @param registry STOMP endpoint registry
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        /*
         * 1. STOMP endpoint with SockJS fallback for legacy browsers
         */
        registry.addEndpoint("/ws-stock")
                .setAllowedOriginPatterns("*")
                .withSockJS();

        /*
         * 2. Pure WebSocket endpoint for modern clients and mobile apps
         */
        registry.addEndpoint("/ws-stock")
                .setAllowedOriginPatterns("*");
    }
}
