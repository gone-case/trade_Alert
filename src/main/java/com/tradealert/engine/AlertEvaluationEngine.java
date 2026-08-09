package com.tradealert.engine;

import com.tradealert.model.Alert;
import com.tradealert.model.AlertStatus;
import com.tradealert.model.ConditionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class AlertEvaluationEngine {

    /**
     * Evaluates whether an alert condition is triggered given the current price.
     *
     * @param alert        The alert containing condition type, threshold, and ticker baseline
     * @param currentPrice The current fetched price of the ticker
     * @return true if the alert condition is satisfied/breached, false otherwise
     */
    public boolean evaluate(Alert alert, BigDecimal currentPrice) {
        if (alert == null || currentPrice == null) {
            return false;
        }

        if (alert.getStatus() != AlertStatus.ACTIVE) {
            return false;
        }

        ConditionType conditionType = alert.getConditionType();
        BigDecimal threshold = alert.getThreshold();

        if (conditionType == null || threshold == null) {
            return false;
        }

        return switch (conditionType) {
            case ABOVE -> currentPrice.compareTo(threshold) > 0;
            case BELOW -> currentPrice.compareTo(threshold) < 0;
            case PCT_CHANGE -> isPctChangeBreached(alert, currentPrice);
        };
    }

    /**
     * Percentage change calculation:
     * Compares the percentage change between last known price (if set) or threshold and current price.
     */
    private boolean isPctChangeBreached(Alert alert, BigDecimal currentPrice) {
        BigDecimal basePrice = alert.getTicker() != null && alert.getTicker().getLastPrice() != null
                ? alert.getTicker().getLastPrice()
                : alert.getThreshold();

        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) == 0) {
            return false;
        }

        BigDecimal priceDiff = currentPrice.subtract(basePrice).abs();
        BigDecimal pctChange = priceDiff.divide(basePrice, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        return pctChange.compareTo(alert.getThreshold()) >= 0;
    }
}
