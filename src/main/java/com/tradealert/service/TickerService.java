package com.tradealert.service;

import com.tradealert.model.Ticker;
import com.tradealert.repository.TickerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TickerService {

    private final TickerRepository tickerRepository;
    private final PriceFetchService priceFetchService;

    public TickerService(TickerRepository tickerRepository, PriceFetchService priceFetchService) {
        this.tickerRepository = tickerRepository;
        this.priceFetchService = priceFetchService;
    }

    @Transactional
    public Ticker getOrCreateTicker(String symbol) {
        String normalizedSymbol = symbol.trim().toUpperCase();
        Optional<Ticker> existing = tickerRepository.findBySymbol(normalizedSymbol);
        if (existing.isPresent()) {
            return existing.get();
        }

        BigDecimal livePrice = priceFetchService.fetchPrice(normalizedSymbol);
        Ticker ticker = Ticker.builder()
                .symbol(normalizedSymbol)
                .lastPrice(livePrice)
                .lastUpdatedAt(LocalDateTime.now())
                .build();

        return tickerRepository.save(ticker);
    }

    public Optional<Ticker> getTickerBySymbol(String symbol) {
        return tickerRepository.findBySymbol(symbol.trim().toUpperCase());
    }

    public List<Ticker> getAllTickers() {
        return tickerRepository.findAll();
    }

    @Transactional
    public Ticker updateTickerPrice(Ticker ticker, BigDecimal newPrice) {
        ticker.setLastPrice(newPrice);
        ticker.setLastUpdatedAt(LocalDateTime.now());
        return tickerRepository.save(ticker);
    }
}
