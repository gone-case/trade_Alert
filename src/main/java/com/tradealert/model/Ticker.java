package com.tradealert.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickers", indexes = {
    @Index(name = "idx_symbol", columnList = "symbol")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String symbol;

    @Column(name = "last_price", precision = 12, scale = 4)
    private BigDecimal lastPrice;

    @Column(name = "last_updated_at")
    private LocalDateTime lastUpdatedAt;
}
