package com.stockportfolio.config;

import com.stockportfolio.enums.Role;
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

/**
 * Startup data initializer component.
 * <p>
 * Automatically provisions initial demo accounts and seeds the complete NSE Top 50 stock master list
 * required for <b>US3: Homepage Live NSE Ticker</b> and <b>US4: Master Stock Database</b> when the application launches.
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Executes seed workflows upon Spring Boot context initialization.
     *
     * @param args incoming command-line arguments
     */
    @Override
    public void run(String... args) {
        /*
         * Execute initial user provisioning and NSE Top 50 stock master seeding
         */
        seedUsers();
        seedStocks();
    }

    /**
     * Seeds initial demo user and administrator accounts if database is empty.
     */
    private void seedUsers() {
        /*
         * Only provision if the users table contains 0 records (idempotent setup)
         */
        if (userRepository.count() == 0) {
            log.info("Seeding initial demo and admin users into database...");

            /*
             * Standard Demo User with ROLE_USER
             */
            User demoUser = User.builder()
                    .username("demo_user")
                    .email("demo.user@stockportfolio.com")
                    .password(passwordEncoder.encode("Password@123"))
                    .fullName("Gunjan Sharma")
                    .roles(new HashSet<>(Set.of(Role.ROLE_USER)))
                    .enabled(true)
                    .build();

            /*
             * Administrator User with ROLE_USER and ROLE_ADMIN
             */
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

    /**
     * Seeds complete NSE Top 50 (NIFTY 50) stocks with base market prices, high/low, and trading volumes.
     */
    private void seedStocks() {
        /*
         * Only provision if the stocks master table is empty
         */
        if (stockRepository.count() == 0) {
            log.info("Seeding complete NSE Top 50 (NIFTY 50) stocks into database...");

            List<Stock> stocks = List.of(
                    // 1-10
                    Stock.builder().symbol("RELIANCE").companyName("Reliance Industries Ltd.").exchange("NSE").sector("Energy").currentPrice(new BigDecimal("2975.50")).previousClose(new BigDecimal("2950.00")).dayHigh(new BigDecimal("2990.00")).dayLow(new BigDecimal("2940.00")).volume(5400000L).build(),
                    Stock.builder().symbol("TCS").companyName("Tata Consultancy Services Ltd.").exchange("NSE").sector("Technology").currentPrice(new BigDecimal("3865.00")).previousClose(new BigDecimal("3840.00")).dayHigh(new BigDecimal("3890.00")).dayLow(new BigDecimal("3820.00")).volume(2300000L).build(),
                    Stock.builder().symbol("HDFCBANK").companyName("HDFC Bank Ltd.").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("1625.30")).previousClose(new BigDecimal("1610.00")).dayHigh(new BigDecimal("1635.00")).dayLow(new BigDecimal("1605.00")).volume(7800000L).build(),
                    Stock.builder().symbol("INFY").companyName("Infosys Ltd.").exchange("NSE").sector("Technology").currentPrice(new BigDecimal("1540.80")).previousClose(new BigDecimal("1530.00")).dayHigh(new BigDecimal("1555.00")).dayLow(new BigDecimal("1525.00")).volume(4100000L).build(),
                    Stock.builder().symbol("ICICIBANK").companyName("ICICI Bank Ltd.").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("1120.40")).previousClose(new BigDecimal("1115.00")).dayHigh(new BigDecimal("1130.00")).dayLow(new BigDecimal("1110.00")).volume(6200000L).build(),
                    Stock.builder().symbol("HINDUNILVR").companyName("Hindustan Unilever Ltd.").exchange("NSE").sector("Consumer Goods").currentPrice(new BigDecimal("2480.00")).previousClose(new BigDecimal("2465.00")).dayHigh(new BigDecimal("2495.00")).dayLow(new BigDecimal("2450.00")).volume(1600000L).build(),
                    Stock.builder().symbol("ITC").companyName("ITC Ltd.").exchange("NSE").sector("Consumer Goods").currentPrice(new BigDecimal("435.50")).previousClose(new BigDecimal("432.00")).dayHigh(new BigDecimal("438.00")).dayLow(new BigDecimal("430.00")).volume(9500000L).build(),
                    Stock.builder().symbol("SBIN").companyName("State Bank of India").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("785.20")).previousClose(new BigDecimal("780.00")).dayHigh(new BigDecimal("792.00")).dayLow(new BigDecimal("778.00")).volume(8400000L).build(),
                    Stock.builder().symbol("BHARTIARTL").companyName("Bharti Airtel Ltd.").exchange("NSE").sector("Telecom").currentPrice(new BigDecimal("1420.00")).previousClose(new BigDecimal("1405.00")).dayHigh(new BigDecimal("1430.00")).dayLow(new BigDecimal("1395.00")).volume(3100000L).build(),
                    Stock.builder().symbol("KOTAKBANK").companyName("Kotak Mahindra Bank Ltd.").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("1780.00")).previousClose(new BigDecimal("1765.00")).dayHigh(new BigDecimal("1790.00")).dayLow(new BigDecimal("1755.00")).volume(2100000L).build(),

                    // 11-20
                    Stock.builder().symbol("LT").companyName("Larsen & Toubro Ltd.").exchange("NSE").sector("Infrastructure").currentPrice(new BigDecimal("3650.00")).previousClose(new BigDecimal("3620.00")).dayHigh(new BigDecimal("3680.00")).dayLow(new BigDecimal("3600.00")).volume(1800000L).build(),
                    Stock.builder().symbol("AXISBANK").companyName("Axis Bank Ltd.").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("1190.00")).previousClose(new BigDecimal("1180.00")).dayHigh(new BigDecimal("1205.00")).dayLow(new BigDecimal("1175.00")).volume(4500000L).build(),
                    Stock.builder().symbol("ASIANPAINT").companyName("Asian Paints Ltd.").exchange("NSE").sector("Consumer Goods").currentPrice(new BigDecimal("2910.00")).previousClose(new BigDecimal("2930.00")).dayHigh(new BigDecimal("2940.00")).dayLow(new BigDecimal("2895.00")).volume(950000L).build(),
                    Stock.builder().symbol("MARUTI").companyName("Maruti Suzuki India Ltd.").exchange("NSE").sector("Automobile").currentPrice(new BigDecimal("12450.00")).previousClose(new BigDecimal("12350.00")).dayHigh(new BigDecimal("12550.00")).dayLow(new BigDecimal("12300.00")).volume(450000L).build(),
                    Stock.builder().symbol("TATAMOTORS").companyName("Tata Motors Ltd.").exchange("NSE").sector("Automobile").currentPrice(new BigDecimal("980.50")).previousClose(new BigDecimal("970.00")).dayHigh(new BigDecimal("995.00")).dayLow(new BigDecimal("965.00")).volume(5200000L).build(),
                    Stock.builder().symbol("SUNPHARMA").companyName("Sun Pharmaceutical Industries Ltd.").exchange("NSE").sector("Healthcare").currentPrice(new BigDecimal("1520.00")).previousClose(new BigDecimal("1505.00")).dayHigh(new BigDecimal("1535.00")).dayLow(new BigDecimal("1498.00")).volume(1900000L).build(),
                    Stock.builder().symbol("TITAN").companyName("Titan Company Ltd.").exchange("NSE").sector("Consumer Goods").currentPrice(new BigDecimal("3380.00")).previousClose(new BigDecimal("3400.00")).dayHigh(new BigDecimal("3420.00")).dayLow(new BigDecimal("3360.00")).volume(870000L).build(),
                    Stock.builder().symbol("BAJFINANCE").companyName("Bajaj Finance Ltd.").exchange("NSE").sector("Finance").currentPrice(new BigDecimal("7150.00")).previousClose(new BigDecimal("7100.00")).dayHigh(new BigDecimal("7220.00")).dayLow(new BigDecimal("7060.00")).volume(1200000L).build(),
                    Stock.builder().symbol("BAJAJFINSV").companyName("Bajaj Finserv Ltd.").exchange("NSE").sector("Finance").currentPrice(new BigDecimal("1610.00")).previousClose(new BigDecimal("1595.00")).dayHigh(new BigDecimal("1625.00")).dayLow(new BigDecimal("1585.00")).volume(1400000L).build(),
                    Stock.builder().symbol("ULTRACEMCO").companyName("UltraTech Cement Ltd.").exchange("NSE").sector("Materials").currentPrice(new BigDecimal("10900.00")).previousClose(new BigDecimal("10800.00")).dayHigh(new BigDecimal("10980.00")).dayLow(new BigDecimal("10750.00")).volume(340000L).build(),

                    // 21-30
                    Stock.builder().symbol("NESTLEIND").companyName("Nestle India Ltd.").exchange("NSE").sector("Consumer Goods").currentPrice(new BigDecimal("2510.00")).previousClose(new BigDecimal("2525.00")).dayHigh(new BigDecimal("2540.00")).dayLow(new BigDecimal("2495.00")).volume(480000L).build(),
                    Stock.builder().symbol("ONGC").companyName("Oil & Natural Gas Corporation Ltd.").exchange("NSE").sector("Energy").currentPrice(new BigDecimal("278.00")).previousClose(new BigDecimal("274.00")).dayHigh(new BigDecimal("281.00")).dayLow(new BigDecimal("272.00")).volume(12500000L).build(),
                    Stock.builder().symbol("NTPC").companyName("NTPC Ltd.").exchange("NSE").sector("Energy").currentPrice(new BigDecimal("365.00")).previousClose(new BigDecimal("360.00")).dayHigh(new BigDecimal("369.00")).dayLow(new BigDecimal("358.00")).volume(8900000L).build(),
                    Stock.builder().symbol("POWERGRID").companyName("Power Grid Corporation of India Ltd.").exchange("NSE").sector("Energy").currentPrice(new BigDecimal("315.00")).previousClose(new BigDecimal("312.00")).dayHigh(new BigDecimal("318.00")).dayLow(new BigDecimal("310.00")).volume(7600000L).build(),
                    Stock.builder().symbol("MM").companyName("Mahindra & Mahindra Ltd.").exchange("NSE").sector("Automobile").currentPrice(new BigDecimal("2760.00")).previousClose(new BigDecimal("2720.00")).dayHigh(new BigDecimal("2785.00")).dayLow(new BigDecimal("2705.00")).volume(2300000L).build(),
                    Stock.builder().symbol("JSWSTEEL").companyName("JSW Steel Ltd.").exchange("NSE").sector("Metals").currentPrice(new BigDecimal("925.00")).previousClose(new BigDecimal("935.00")).dayHigh(new BigDecimal("942.00")).dayLow(new BigDecimal("918.00")).volume(3400000L).build(),
                    Stock.builder().symbol("TATASTEEL").companyName("Tata Steel Ltd.").exchange("NSE").sector("Metals").currentPrice(new BigDecimal("174.50")).previousClose(new BigDecimal("172.00")).dayHigh(new BigDecimal("176.50")).dayLow(new BigDecimal("171.00")).volume(21000000L).build(),
                    Stock.builder().symbol("ADANIENT").companyName("Adani Enterprises Ltd.").exchange("NSE").sector("Diversified").currentPrice(new BigDecimal("3180.00")).previousClose(new BigDecimal("3140.00")).dayHigh(new BigDecimal("3220.00")).dayLow(new BigDecimal("3120.00")).volume(1800000L).build(),
                    Stock.builder().symbol("ADANIPORTS").companyName("Adani Ports and SEZ Ltd.").exchange("NSE").sector("Infrastructure").currentPrice(new BigDecimal("1440.00")).previousClose(new BigDecimal("1425.00")).dayHigh(new BigDecimal("1455.00")).dayLow(new BigDecimal("1415.00")).volume(2900000L).build(),
                    Stock.builder().symbol("COALINDIA").companyName("Coal India Ltd.").exchange("NSE").sector("Energy").currentPrice(new BigDecimal("495.00")).previousClose(new BigDecimal("490.00")).dayHigh(new BigDecimal("502.00")).dayLow(new BigDecimal("487.00")).volume(6700000L).build(),

                    // 31-40
                    Stock.builder().symbol("HCLTECH").companyName("HCL Technologies Ltd.").exchange("NSE").sector("Technology").currentPrice(new BigDecimal("1450.00")).previousClose(new BigDecimal("1440.00")).dayHigh(new BigDecimal("1465.00")).dayLow(new BigDecimal("1432.00")).volume(2200000L).build(),
                    Stock.builder().symbol("WIPRO").companyName("Wipro Ltd.").exchange("NSE").sector("Technology").currentPrice(new BigDecimal("490.00")).previousClose(new BigDecimal("485.00")).dayHigh(new BigDecimal("496.00")).dayLow(new BigDecimal("482.00")).volume(5100000L).build(),
                    Stock.builder().symbol("TECHM").companyName("Tech Mahindra Ltd.").exchange("NSE").sector("Technology").currentPrice(new BigDecimal("1380.00")).previousClose(new BigDecimal("1370.00")).dayHigh(new BigDecimal("1395.00")).dayLow(new BigDecimal("1360.00")).volume(1600000L).build(),
                    Stock.builder().symbol("LTIM").companyName("LTIMindtree Ltd.").exchange("NSE").sector("Technology").currentPrice(new BigDecimal("5120.00")).previousClose(new BigDecimal("5080.00")).dayHigh(new BigDecimal("5180.00")).dayLow(new BigDecimal("5040.00")).volume(620000L).build(),
                    Stock.builder().symbol("INDUSINDBK").companyName("IndusInd Bank Ltd.").exchange("NSE").sector("Banking").currentPrice(new BigDecimal("1460.00")).previousClose(new BigDecimal("1475.00")).dayHigh(new BigDecimal("1485.00")).dayLow(new BigDecimal("1445.00")).volume(2800000L).build(),
                    Stock.builder().symbol("GRASIM").companyName("Grasim Industries Ltd.").exchange("NSE").sector("Materials").currentPrice(new BigDecimal("2420.00")).previousClose(new BigDecimal("2395.00")).dayHigh(new BigDecimal("2440.00")).dayLow(new BigDecimal("2380.00")).volume(840000L).build(),
                    Stock.builder().symbol("HEROMOTOCO").companyName("Hero MotoCorp Ltd.").exchange("NSE").sector("Automobile").currentPrice(new BigDecimal("5460.00")).previousClose(new BigDecimal("5410.00")).dayHigh(new BigDecimal("5520.00")).dayLow(new BigDecimal("5380.00")).volume(540000L).build(),
                    Stock.builder().symbol("BAJAJ-AUTO").companyName("Bajaj Auto Ltd.").exchange("NSE").sector("Automobile").currentPrice(new BigDecimal("9720.00")).previousClose(new BigDecimal("9650.00")).dayHigh(new BigDecimal("9800.00")).dayLow(new BigDecimal("9580.00")).volume(420000L).build(),
                    Stock.builder().symbol("EICHERMOT").companyName("Eicher Motors Ltd.").exchange("NSE").sector("Automobile").currentPrice(new BigDecimal("4780.00")).previousClose(new BigDecimal("4720.00")).dayHigh(new BigDecimal("4830.00")).dayLow(new BigDecimal("4690.00")).volume(730000L).build(),
                    Stock.builder().symbol("APOLLOHOSP").companyName("Apollo Hospitals Enterprise Ltd.").exchange("NSE").sector("Healthcare").currentPrice(new BigDecimal("6180.00")).previousClose(new BigDecimal("6120.00")).dayHigh(new BigDecimal("6240.00")).dayLow(new BigDecimal("6080.00")).volume(510000L).build(),

                    // 41-50
                    Stock.builder().symbol("DRREDDY").companyName("Dr. Reddy's Laboratories Ltd.").exchange("NSE").sector("Healthcare").currentPrice(new BigDecimal("6820.00")).previousClose(new BigDecimal("6770.00")).dayHigh(new BigDecimal("6880.00")).dayLow(new BigDecimal("6730.00")).volume(620000L).build(),
                    Stock.builder().symbol("CIPLA").companyName("Cipla Ltd.").exchange("NSE").sector("Healthcare").currentPrice(new BigDecimal("1510.00")).previousClose(new BigDecimal("1495.00")).dayHigh(new BigDecimal("1525.00")).dayLow(new BigDecimal("1485.00")).volume(1800000L).build(),
                    Stock.builder().symbol("DIVISLAB").companyName("Divi's Laboratories Ltd.").exchange("NSE").sector("Healthcare").currentPrice(new BigDecimal("4380.00")).previousClose(new BigDecimal("4340.00")).dayHigh(new BigDecimal("4420.00")).dayLow(new BigDecimal("4310.00")).volume(580000L).build(),
                    Stock.builder().symbol("BRITANNIA").companyName("Britannia Industries Ltd.").exchange("NSE").sector("Consumer Goods").currentPrice(new BigDecimal("5320.00")).previousClose(new BigDecimal("5280.00")).dayHigh(new BigDecimal("5360.00")).dayLow(new BigDecimal("5250.00")).volume(640000L).build(),
                    Stock.builder().symbol("TATACONSUM").companyName("Tata Consumer Products Ltd.").exchange("NSE").sector("Consumer Goods").currentPrice(new BigDecimal("1125.00")).previousClose(new BigDecimal("1110.00")).dayHigh(new BigDecimal("1138.00")).dayLow(new BigDecimal("1102.00")).volume(2100000L).build(),
                    Stock.builder().symbol("BPCL").companyName("Bharat Petroleum Corporation Ltd.").exchange("NSE").sector("Energy").currentPrice(new BigDecimal("318.00")).previousClose(new BigDecimal("322.00")).dayHigh(new BigDecimal("326.00")).dayLow(new BigDecimal("314.00")).volume(8200000L).build(),
                    Stock.builder().symbol("HINDALCO").companyName("Hindalco Industries Ltd.").exchange("NSE").sector("Metals").currentPrice(new BigDecimal("675.00")).previousClose(new BigDecimal("665.00")).dayHigh(new BigDecimal("682.00")).dayLow(new BigDecimal("660.00")).volume(4900000L).build(),
                    Stock.builder().symbol("SBILIFE").companyName("SBI Life Insurance Company Ltd.").exchange("NSE").sector("Insurance").currentPrice(new BigDecimal("1540.00")).previousClose(new BigDecimal("1525.00")).dayHigh(new BigDecimal("1555.00")).dayLow(new BigDecimal("1515.00")).volume(1300000L).build(),
                    Stock.builder().symbol("HDFCLIFE").companyName("HDFC Life Insurance Company Ltd.").exchange("NSE").sector("Insurance").currentPrice(new BigDecimal("620.00")).previousClose(new BigDecimal("615.00")).dayHigh(new BigDecimal("628.00")).dayLow(new BigDecimal("610.00")).volume(3100000L).build(),
                    Stock.builder().symbol("SHRIRAMFIN").companyName("Shriram Finance Ltd.").exchange("NSE").sector("Finance").currentPrice(new BigDecimal("2880.00")).previousClose(new BigDecimal("2840.00")).dayHigh(new BigDecimal("2910.00")).dayLow(new BigDecimal("2820.00")).volume(1100000L).build()
            );

            stockRepository.saveAll(stocks);
            log.info("Initialized {} master NSE Top 50 stocks.", stocks.size());
        }
    }
}
