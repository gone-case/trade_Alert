package com.tradealert.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PriceFetchService {

    private static final Logger logger = LoggerFactory.getLogger(PriceFetchService.class);

    @Value("${price.api.provider:mock}")
    private String apiProvider;

    @Value("${price.api.key:mock_key}")
    private String apiKey;

    @Value("${price.api.base-url:https://www.alphavantage.co/query}")
    private String baseUrl;

    private final RestTemplate restTemplate;
    private final Map<String, CacheEntry> priceCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_SECONDS = 30; // 30 second cache TTL for poll cycles

    public PriceFetchService() {
        this.restTemplate = new RestTemplate();
    }

    public PriceFetchService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public BigDecimal fetchPrice(String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            return null;
        }

        String normalizedSymbol = symbol.trim().toUpperCase();

        // Check cache first
        CacheEntry cached = priceCache.get(normalizedSymbol);
        if (cached != null && cached.timestamp.isAfter(LocalDateTime.now().minusSeconds(CACHE_TTL_SECONDS))) {
            logger.debug("Cache hit for symbol: {}", normalizedSymbol);
            return cached.price;
        }

        BigDecimal price = null;
        int maxRetries = 3;
        int attempt = 0;

        while (attempt < maxRetries && price == null) {
            attempt++;
            try {
                if ("alphavantage".equalsIgnoreCase(apiProvider)) {
                    price = fetchFromAlphaVantage(normalizedSymbol);
                } else {
                    price = fetchMockPrice(normalizedSymbol);
                }
            } catch (Exception e) {
                logger.warn("Attempt {} failed to fetch price for {}: {}", attempt, normalizedSymbol, e.getMessage());
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(100L * attempt); // Backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }

        if (price != null) {
            priceCache.put(normalizedSymbol, new CacheEntry(price, LocalDateTime.now()));
        } else if (cached != null) {
            // Fallback to stale cache if fetch fails completely
            logger.warn("Fetch failed. Returning stale cached price for {}", normalizedSymbol);
            return cached.price;
        }

        return price;
    }

    private BigDecimal fetchFromAlphaVantage(String symbol) {
        String url = String.format("%s?function=GLOBAL_QUOTE&symbol=%s&apikey=%s", baseUrl, symbol, apiKey);
        Map<?, ?> response = restTemplate.getForObject(url, Map.class);
        if (response != null && response.containsKey("Global Quote")) {
            Map<?, ?> quote = (Map<?, ?>) response.get("Global Quote");
            if (quote.containsKey("05. price")) {
                String priceStr = (String) quote.get("05. price");
                return new BigDecimal(priceStr).setScale(4, RoundingMode.HALF_UP);
            }
        }
        throw new RuntimeException("Invalid response format from Alpha Vantage");
    }

    private BigDecimal fetchMockPrice(String symbol) {
        // Deterministic baseline with slight realistic variance
        double base = Math.abs(symbol.hashCode() % 500) + 50.0;
        double jitter = (new Random().nextDouble() - 0.5) * 2.0;
        return BigDecimal.valueOf(base + jitter).setScale(4, RoundingMode.HALF_UP);
    }

    public void clearCache() {
        priceCache.clear();
    }

    public boolean isCached(String symbol) {
        if (symbol == null) return false;
        CacheEntry cached = priceCache.get(symbol.toUpperCase());
        return cached != null && cached.timestamp.isAfter(LocalDateTime.now().minusSeconds(CACHE_TTL_SECONDS));
    }

    private static class CacheEntry {
        final BigDecimal price;
        final LocalDateTime timestamp;

        CacheEntry(BigDecimal price, LocalDateTime timestamp) {
            this.price = price;
            this.timestamp = timestamp;
        }
    }
}
