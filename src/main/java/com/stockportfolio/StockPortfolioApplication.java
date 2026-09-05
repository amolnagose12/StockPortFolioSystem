package com.stockportfolio;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the Real-Time Stock Portfolio Alerts &amp; Monitoring System application.
 * <p>
 * Enabled features:
 * <ul>
 *   <li>{@link EnableScheduling} &mdash; Background price simulation and scheduled tasks.</li>
 *   <li>{@link EnableAsync} &mdash; Asynchronous messaging and email notification handling.</li>
 * </ul>
 * </p>
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class StockPortfolioApplication {

    /**
     * Application bootstrapper.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        /*
         * 1. Load environment variables from local .env file if present.
         *    Injects missing properties into System properties so Spring Boot resolves them in application.yml.
         */
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(entry -> {
            if (System.getProperty(entry.getKey()) == null && System.getenv(entry.getKey()) == null) {
                System.setProperty(entry.getKey(), entry.getValue());
            }
        });

        /*
         * 2. Launch Spring Boot application context
         */
        SpringApplication.run(StockPortfolioApplication.class, args);
    }
}
