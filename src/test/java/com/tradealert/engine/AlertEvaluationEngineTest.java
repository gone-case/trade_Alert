package com.tradealert.engine;

import com.tradealert.model.Alert;
import com.tradealert.model.AlertStatus;
import com.tradealert.model.ConditionType;
import com.tradealert.model.Ticker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AlertEvaluationEngineTest {

    private AlertEvaluationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new AlertEvaluationEngine();
    }

    @Test
    @DisplayName("Should return true when price rises above threshold for ABOVE condition")
    void testAboveConditionBreached() {
        Ticker ticker = Ticker.builder().symbol("AAPL").lastPrice(new BigDecimal("150.00")).build();
        Alert alert = Alert.builder()
                .ticker(ticker)
                .conditionType(ConditionType.ABOVE)
                .threshold(new BigDecimal("170.00"))
                .status(AlertStatus.ACTIVE)
                .build();

        boolean result = engine.evaluate(alert, new BigDecimal("175.50"));
        assertTrue(result, "Alert should trigger when price exceeds threshold");
    }

    @Test
    @DisplayName("Should return true when price drops below threshold for BELOW condition")
    void testBelowConditionBreached() {
        Ticker ticker = Ticker.builder().symbol("TSLA").lastPrice(new BigDecimal("220.00")).build();
        Alert alert = Alert.builder()
                .ticker(ticker)
                .conditionType(ConditionType.BELOW)
                .threshold(new BigDecimal("200.00"))
                .status(AlertStatus.ACTIVE)
                .build();

        boolean result = engine.evaluate(alert, new BigDecimal("195.00"));
        assertTrue(result, "Alert should trigger when price drops below threshold");
    }

    @Test
    @DisplayName("Should return true when percentage change exceeds threshold")
    void testPctChangeConditionBreached() {
        Ticker ticker = Ticker.builder().symbol("NVDA").lastPrice(new BigDecimal("100.00")).build();
        Alert alert = Alert.builder()
                .ticker(ticker)
                .conditionType(ConditionType.PCT_CHANGE)
                .threshold(new BigDecimal("5.00")) // 5% change threshold
                .status(AlertStatus.ACTIVE)
                .build();

        boolean result = engine.evaluate(alert, new BigDecimal("106.00")); // 6% change
        assertTrue(result, "Alert should trigger when pct change >= threshold");
    }

    @Test
    @DisplayName("Edge Case: Should return false when current price equals exact threshold for ABOVE condition")
    void testExactThresholdEdgeCase() {
        Ticker ticker = Ticker.builder().symbol("AAPL").lastPrice(new BigDecimal("150.00")).build();
        Alert alert = Alert.builder()
                .ticker(ticker)
                .conditionType(ConditionType.ABOVE)
                .threshold(new BigDecimal("170.00"))
                .status(AlertStatus.ACTIVE)
                .build();

        boolean result = engine.evaluate(alert, new BigDecimal("170.00"));
        assertFalse(result, "Alert should not trigger when price is exactly equal to threshold for ABOVE");
    }

    @Test
    @DisplayName("Edge Case: Should return false when price is null or alert is null")
    void testNullPriceHandling() {
        Ticker ticker = Ticker.builder().symbol("AAPL").build();
        Alert alert = Alert.builder()
                .ticker(ticker)
                .conditionType(ConditionType.ABOVE)
                .threshold(new BigDecimal("170.00"))
                .status(AlertStatus.ACTIVE)
                .build();

        assertFalse(engine.evaluate(alert, null), "Evaluation should return false if price is null");
        assertFalse(engine.evaluate(null, new BigDecimal("180.00")), "Evaluation should return false if alert is null");
    }

    @Test
    @DisplayName("Should return false if alert is PAUSED or DELETED")
    void testInactiveAlertNotEvaluated() {
        Ticker ticker = Ticker.builder().symbol("AAPL").build();
        Alert alert = Alert.builder()
                .ticker(ticker)
                .conditionType(ConditionType.ABOVE)
                .threshold(new BigDecimal("170.00"))
                .status(AlertStatus.PAUSED)
                .build();

        boolean result = engine.evaluate(alert, new BigDecimal("200.00"));
        assertFalse(result, "Paused alert should never evaluate to true");
    }
}
