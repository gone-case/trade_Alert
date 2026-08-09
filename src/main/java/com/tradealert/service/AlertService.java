package com.tradealert.service;

import com.tradealert.dto.AlertRequest;
import com.tradealert.dto.AlertResponse;
import com.tradealert.model.*;
import com.tradealert.repository.AlertRepository;
import com.tradealert.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertService {

    private final AlertRepository alertRepository;
    private final UserRepository userRepository;
    private final TickerService tickerService;

    public AlertService(AlertRepository alertRepository, UserRepository userRepository, TickerService tickerService) {
        this.alertRepository = alertRepository;
        this.userRepository = userRepository;
        this.tickerService = tickerService;
    }

    @Transactional
    public AlertResponse createAlert(String username, AlertRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        Ticker ticker = tickerService.getOrCreateTicker(request.getSymbol());

        Alert alert = Alert.builder()
                .user(user)
                .ticker(ticker)
                .conditionType(request.getConditionType())
                .threshold(request.getThreshold())
                .status(AlertStatus.ACTIVE)
                .oneTime(request.getOneTime() != null ? request.getOneTime() : true)
                .build();

        Alert saved = alertRepository.save(alert);
        return mapToResponse(saved);
    }

    public List<AlertResponse> getUserAlerts(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        return alertRepository.findByUserIdAndStatusNot(user.getId(), AlertStatus.DELETED)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public AlertResponse getAlertById(String username, Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found with id: " + alertId));

        if (!alert.getUser().getUsername().equals(username) && alert.getUser().getRole() != Role.ADMIN) {
            throw new SecurityException("Unauthorized access to alert");
        }

        return mapToResponse(alert);
    }

    @Transactional
    public AlertResponse pauseAlert(String username, Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found with id: " + alertId));

        if (!alert.getUser().getUsername().equals(username)) {
            throw new SecurityException("Unauthorized access to alert");
        }

        if (alert.getStatus() == AlertStatus.ACTIVE) {
            alert.setStatus(AlertStatus.PAUSED);
        } else if (alert.getStatus() == AlertStatus.PAUSED) {
            alert.setStatus(AlertStatus.ACTIVE);
        }

        Alert updated = alertRepository.save(alert);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteAlert(String username, Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found with id: " + alertId));

        if (!alert.getUser().getUsername().equals(username) && alert.getUser().getRole() != Role.ADMIN) {
            throw new SecurityException("Unauthorized access to alert");
        }

        alert.setStatus(AlertStatus.DELETED);
        alertRepository.save(alert);
    }

    public List<AlertResponse> getAllAlertsAdmin() {
        return alertRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public AlertResponse mapToResponse(Alert alert) {
        return AlertResponse.builder()
                .id(alert.getId())
                .userId(alert.getUser().getId())
                .symbol(alert.getTicker().getSymbol())
                .conditionType(alert.getConditionType())
                .threshold(alert.getThreshold())
                .status(alert.getStatus())
                .oneTime(alert.getOneTime())
                .createdAt(alert.getCreatedAt())
                .triggeredAt(alert.getTriggeredAt())
                .build();
    }
}
