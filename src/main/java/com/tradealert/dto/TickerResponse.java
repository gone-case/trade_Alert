package com.tradealert.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TickerResponse {
    private Long id;
    private String symbol;
    private BigDecimal lastPrice;
    private LocalDateTime lastUpdatedAt;
}
