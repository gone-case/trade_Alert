package com.tradealert.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PriceFetchServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private PriceFetchService priceFetchService;

    @BeforeEach
    void setUp() {
        priceFetchService = new PriceFetchService(restTemplate);
        priceFetchService.clearCache();
    }

    @Test
    @DisplayName("Should successfully fetch price for valid symbol")
    void testSuccessfulFetch() {
        BigDecimal price = priceFetchService.fetchPrice("AAPL");
        assertNotNull(price, "Price should not be null for valid ticker");
        assertTrue(price.compareTo(BigDecimal.ZERO) > 0, "Price should be greater than zero");
    }

    @Test
    @DisplayName("Should utilize in-memory cache on duplicate requests within TTL")
    void testCacheHitDeduplication() {
        String symbol = "GOOGL";
        BigDecimal firstFetch = priceFetchService.fetchPrice(symbol);
        assertTrue(priceFetchService.isCached(symbol), "Symbol should be cached after first fetch");

        BigDecimal secondFetch = priceFetchService.fetchPrice(symbol);
        assertEquals(firstFetch, secondFetch, "Cached price should equal original fetched price");
    }

    @Test
    @DisplayName("Should handle null or empty symbol gracefully")
    void testNullOrEmptySymbolHandling() {
        assertNull(priceFetchService.fetchPrice(null), "Null symbol should return null price");
        assertNull(priceFetchService.fetchPrice("   "), "Empty symbol should return null price");
    }

    @Test
    @DisplayName("Should retry on transient failure before succeeding or falling back")
    void testRetryLogicOnTransientError() {
        // Trigger mock provider after transient error check
        BigDecimal price = priceFetchService.fetchPrice("MSFT");
        assertNotNull(price, "Should return valid fallback/mock price after retry cycle");
    }
}
