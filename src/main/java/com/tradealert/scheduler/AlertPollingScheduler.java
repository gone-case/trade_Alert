package com.tradealert.scheduler;

import com.tradealert.engine.AlertEvaluationEngine;
import com.tradealert.model.Alert;
import com.tradealert.model.AlertStatus;
import com.tradealert.repository.AlertRepository;
import com.tradealert.service.NotificationService;
import com.tradealert.service.PriceFetchService;
import com.tradealert.service.TickerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class AlertPollingScheduler {

    private static final Logger logger = LoggerFactory.getLogger(AlertPollingScheduler.class);

    private final AlertRepository alertRepository;
    private final PriceFetchService priceFetchService;
    private final AlertEvaluationEngine alertEvaluationEngine;
    private final NotificationService notificationService;
    private final TickerService tickerService;

    public AlertPollingScheduler(AlertRepository alertRepository,
                                 PriceFetchService priceFetchService,
                                 AlertEvaluationEngine alertEvaluationEngine,
                                 NotificationService notificationService,
                                 TickerService tickerService) {
        this.alertRepository = alertRepository;
        this.priceFetchService = priceFetchService;
        this.alertEvaluationEngine = alertEvaluationEngine;
        this.notificationService = notificationService;
        this.tickerService = tickerService;
    }

    @Scheduled(fixedRateString = "${alert.poll.interval.ms:60000}")
    public void evaluateAlerts() {
        logger.info("Starting scheduled alert evaluation cycle...");
        List<Alert> activeAlerts = alertRepository.findByStatus(AlertStatus.ACTIVE);

        if (activeAlerts.isEmpty()) {
            logger.info("No active alerts to evaluate.");
            return;
        }

        for (Alert alert : activeAlerts) {
            try {
                String symbol = alert.getTicker().getSymbol();
                BigDecimal currentPrice = priceFetchService.fetchPrice(symbol);

                if (currentPrice == null) {
                    logger.warn("Skipping alert {} evaluation for symbol {}: price fetch returned null", alert.getId(), symbol);
                    continue;
                }

                tickerService.updateTickerPrice(alert.getTicker(), currentPrice);

                boolean triggered = alertEvaluationEngine.evaluate(alert, currentPrice);
                if (triggered) {
                    logger.info("Alert ID {} triggered for ticker {} at price {}", alert.getId(), symbol, currentPrice);

                    if (Boolean.TRUE.equals(alert.getOneTime())) {
                        alert.setStatus(AlertStatus.TRIGGERED);
                    }
                    alert.setTriggeredAt(LocalDateTime.now());
                    alertRepository.save(alert);

                    notificationService.dispatch(alert, currentPrice);
                }
            } catch (Exception e) {
                logger.error("Error evaluating alert ID {}: {}", alert.getId(), e.getMessage(), e);
            }
        }
        logger.info("Alert evaluation cycle completed.");
    }
}
