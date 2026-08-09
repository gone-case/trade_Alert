package com.tradealert.dto;

import com.tradealert.model.ConditionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AlertRequest {

    @NotBlank(message = "Ticker symbol is required")
    private String symbol;

    @NotNull(message = "Condition type is required")
    private ConditionType conditionType;

    @NotNull(message = "Threshold price is required")
    @DecimalMin(value = "0.0001", message = "Threshold must be greater than zero")
    private BigDecimal threshold;

    private Boolean oneTime = true;
}
