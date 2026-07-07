package com.climalert.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.climalert.model.Alert;
import com.climalert.model.WeatherReading;
import com.climalert.notification.EmailNotificationService;
import com.climalert.repository.AlertRepository;
import com.climalert.repository.WeatherReadingRepository;

@Service
public class AlertService {

    static final double TEMP_THRESHOLD_C = 35.0;
    static final int HUMIDITY_THRESHOLD_PCT = 60;

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final WeatherReadingRepository weatherReadingRepository;
    private final AlertRepository alertRepository;
    private final EmailNotificationService emailNotificationService;

    public AlertService(WeatherReadingRepository weatherReadingRepository,
                         AlertRepository alertRepository,
                         EmailNotificationService emailNotificationService) {
        this.weatherReadingRepository = weatherReadingRepository;
        this.alertRepository = alertRepository;
        this.emailNotificationService = emailNotificationService;
    }

    public void evaluateLatestReading() {
        weatherReadingRepository.findFirstByOrderByObservedAtDesc().ifPresent(this::evaluate);
    }

    void evaluate(WeatherReading reading) {
        String reason = buildReasonIfCritical(reading);
        if (reason == null) {
            return;
        }
        Alert alert = new Alert(reading, reason);
        alertRepository.save(alert);
        try {
            emailNotificationService.sendAlertEmail(reading, reason);
            alert.setNotificationSent(true);
        } catch (Exception ex) {
            log.error("Fallo al enviar el correo de alerta", ex);
        }
        alertRepository.save(alert);
    }

    String buildReasonIfCritical(WeatherReading reading) {
        boolean tempCritical = reading.getTemperatureCelsius() != null
                && reading.getTemperatureCelsius() > TEMP_THRESHOLD_C;
        boolean humidityCritical = reading.getHumidityPercent() != null
                && reading.getHumidityPercent() > HUMIDITY_THRESHOLD_PCT;

        if (!(tempCritical && humidityCritical)) {
            return null;
        }

        return new StringBuilder("Condicion climatica critica detectada: ")
                .append("temperatura ").append(reading.getTemperatureCelsius())
                .append("C supera el umbral de ").append(TEMP_THRESHOLD_C).append("C y ")
                .append("humedad ").append(reading.getHumidityPercent())
                .append("% supera el umbral de ").append(HUMIDITY_THRESHOLD_PCT).append("%.")
                .toString();
    }
}
