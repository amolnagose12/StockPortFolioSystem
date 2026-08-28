package com.stockportfolio.config;

import com.stockportfolio.entity.Role;
import com.stockportfolio.entity.Stock;
import com.stockportfolio.entity.User;
import com.stockportfolio.repository.StockRepository;
import com.stockportfolio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedStocks();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            log.info("Seeding initial demo and admin users into database...");

            User demoUser = User.builder()
                    .username("demo_user")
                    .email("demo.user@stockportfolio.com")
                    .password(passwordEncoder.encode("Password@123"))
                    .fullName("Gunjan Sharma")
                    .roles(new HashSet<>(Set.of(Role.ROLE_USER)))
                    .enabled(true)
                    .build();

            User adminUser = User.builder()
                    .username("admin")
                    .email("admin@stockportfolio.com")
                    .password(passwordEncoder.encode("Password@123"))
                    .fullName("System Administrator")
                    .roles(new HashSet<>(Set.of(Role.ROLE_USER, Role.ROLE_ADMIN)))
                    .enabled(true)
                    .build();

            userRepository.saveAll(List.of(demoUser, adminUser));
            log.info("Initialized default users: 'demo_user' and 'admin' with password: 'Password@123'");
        }
    }

    private void seedStocks() {
        if (stockRepository.count() == 0) {
            log.info("Seeding initial NSE Top 50 stocks into database...");

            List<Stock> stocks = List.of(
                    Stock.builder().symbol("RELIANCE").companyName("Reliance Industries Ltd.").exchange("NSE").sector("Energy").currentPrice(new BigDecimal("2975.50")).previousClose(new BigDecimal("2950.00")).dayHigh(new BigDecimal("2990.00")).dayLow(new BigDecimal("2940.00")).volume(5400000L).build(),
                    Stock.builder().symbol("TCS").companyName("Tata Consultancy Services Ltd.").exchange("NSE").sector("Technology").currentPrice(new BigDecimal("3865.00")).previousClose(new BigDecimal("3840.00")).dayHigh(new BigDecimal("3890.00")).dayLow(new BigDecimal("3820.00")).volume(2300000L).build(),
                    Stock.builder().symbol("HDFCBANK").companyName("HDFC Bank Ltd.").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("1625.30")).previousClose(new BigDecimal("1610.00")).dayHigh(new BigDecimal("1635.00")).dayLow(new BigDecimal("1605.00")).volume(7800000L).build(),
                    Stock.builder().symbol("INFY").companyName("Infosys Ltd.").exchange("NSE").sector("Technology").currentPrice(new BigDecimal("1540.80")).previousClose(new BigDecimal("1530.00")).dayHigh(new BigDecimal("1555.00")).dayLow(new BigDecimal("1525.00")).volume(4100000L).build(),
                    Stock.builder().symbol("ICICIBANK").companyName("ICICI Bank Ltd.").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("1120.40")).previousClose(new BigDecimal("1115.00")).dayHigh(new BigDecimal("1130.00")).dayLow(new BigDecimal("1110.00")).volume(6200000L).build(),
                    Stock.builder().symbol("ITC").companyName("ITC Ltd.").exchange("NSE").sector("Consumer Goods").currentPrice(new BigDecimal("435.50")).previousClose(new BigDecimal("432.00")).dayHigh(new BigDecimal("438.00")).dayLow(new BigDecimal("430.00")).volume(9500000L).build(),
                    Stock.builder().symbol("SBIN").companyName("State Bank of India").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("785.20")).previousClose(new BigDecimal("780.00")).dayHigh(new BigDecimal("792.00")).dayLow(new BigDecimal("778.00")).volume(8400000L).build(),
                    Stock.builder().symbol("BHARTIARTL").companyName("Bharti Airtel Ltd.").exchange("NSE").sector("Telecom").currentPrice(new BigDecimal("1420.00")).previousClose(new BigDecimal("1405.00")).dayHigh(new BigDecimal("1430.00")).dayLow(new BigDecimal("1395.00")).volume(3100000L).build(),
                    Stock.builder().symbol("LT").companyName("Larsen & Toubro Ltd.").exchange("NSE").sector("Infrastructure").currentPrice(new BigDecimal("3650.00")).previousClose(new BigDecimal("3620.00")).dayHigh(new BigDecimal("3680.00")).dayLow(new BigDecimal("3600.00")).volume(1800000L).build(),
                    Stock.builder().symbol("TATAMOTORS").companyName("Tata Motors Ltd.").exchange("NSE").sector("Automobile").currentPrice(new BigDecimal("980.50")).previousClose(new BigDecimal("970.00")).dayHigh(new BigDecimal("995.00")).dayLow(new BigDecimal("965.00")).volume(5200000L).build()
            );

            stockRepository.saveAll(stocks);
            log.info("Initialized {} master NSE stocks.", stocks.size());
        }
    }
}
