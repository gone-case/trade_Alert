package com.tradealert.controller;

import com.tradealert.dto.TickerResponse;
import com.tradealert.model.Ticker;
import com.tradealert.service.TickerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tickers")
public class TickerController {

    private final TickerService tickerService;

    public TickerController(TickerService tickerService) {
        this.tickerService = tickerService;
    }

    @GetMapping
    public ResponseEntity<List<TickerResponse>> getAllTickers() {
        List<TickerResponse> tickers = tickerService.getAllTickers().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tickers);
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<TickerResponse> getTickerBySymbol(@PathVariable String symbol) {
        Ticker ticker = tickerService.getOrCreateTicker(symbol);
        return ResponseEntity.ok(mapToResponse(ticker));
    }

    private TickerResponse mapToResponse(Ticker ticker) {
        return TickerResponse.builder()
                .id(ticker.getId())
                .symbol(ticker.getSymbol())
                .lastPrice(ticker.getLastPrice())
                .lastUpdatedAt(ticker.getLastUpdatedAt())
                .build();
    }
}
