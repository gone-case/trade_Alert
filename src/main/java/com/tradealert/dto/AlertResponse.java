package com.tradealert.dto;

import com.tradealert.model.AlertStatus;
import com.tradealert.model.ConditionType;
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
public class AlertResponse {
    private Long id;
    private Long userId;
    private String symbol;
    private ConditionType conditionType;
    private BigDecimal threshold;
    private AlertStatus status;
    private Boolean oneTime;
    private LocalDateTime createdAt;
    private LocalDateTime triggeredAt;
}
