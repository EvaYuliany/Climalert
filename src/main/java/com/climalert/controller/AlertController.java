package com.climalert.controller;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.climalert.service.AlertService;

@Component
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @Scheduled(fixedRateString = "${climalert.scheduling.alert-check-rate-ms:60000}")
    public void evaluateLatestReading() {
        alertService.evaluateLatestReading();
    }
}
