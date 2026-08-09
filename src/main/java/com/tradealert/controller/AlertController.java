package com.tradealert.controller;

import com.tradealert.dto.AlertRequest;
import com.tradealert.dto.AlertResponse;
import com.tradealert.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping
    public ResponseEntity<AlertResponse> createAlert(@Valid @RequestBody AlertRequest request, Authentication authentication) {
        AlertResponse response = alertService.createAlert(authentication.getName(), request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AlertResponse>> getUserAlerts(Authentication authentication) {
        List<AlertResponse> alerts = alertService.getUserAlerts(authentication.getName());
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertResponse> getAlertById(@PathVariable Long id, Authentication authentication) {
        AlertResponse alert = alertService.getAlertById(authentication.getName(), id);
        return ResponseEntity.ok(alert);
    }

    @PatchMapping("/{id}/pause")
    public ResponseEntity<AlertResponse> pauseAlert(@PathVariable Long id, Authentication authentication) {
        AlertResponse alert = alertService.pauseAlert(authentication.getName(), id);
        return ResponseEntity.ok(alert);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long id, Authentication authentication) {
        alertService.deleteAlert(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
