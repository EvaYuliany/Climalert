package com.climalert.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.climalert.model.Alert;
import com.climalert.model.WeatherReading;
import com.climalert.notification.EmailNotificationService;
import com.climalert.repository.AlertRepository;
import com.climalert.repository.WeatherReadingRepository;

class AlertServiceTest {

    private final WeatherReadingRepository weatherReadingRepository = mock(WeatherReadingRepository.class);
    private final AlertRepository alertRepository = mock(AlertRepository.class);
    private final EmailNotificationService emailNotificationService = mock(EmailNotificationService.class);

    private final AlertService service =
            new AlertService(weatherReadingRepository, alertRepository, emailNotificationService);

    @Test
    void noAlert_whenTemperatureAndHumidityBelowThresholds() {
        WeatherReading reading = readingOf(30.0, 50);
        assertNull(service.buildReasonIfCritical(reading));
    }

    @Test
    void noAlert_whenOnlyTemperatureExceedsThreshold() {
        WeatherReading reading = readingOf(36.0, 40);
        assertNull(service.buildReasonIfCritical(reading));
    }

    @Test
    void noAlert_whenOnlyHumidityExceedsThreshold() {
        WeatherReading reading = readingOf(20.0, 75);
        assertNull(service.buildReasonIfCritical(reading));
    }

    @Test
    void alert_whenTemperatureAndHumidityBothExceedThreshold() {
        WeatherReading reading = readingOf(36.0, 70);
        assertNotNull(service.buildReasonIfCritical(reading));
    }

    @Test
    void noAlert_atExactThresholdBoundary() {
        WeatherReading reading = readingOf(35.0, 60);
        assertNull(service.buildReasonIfCritical(reading));
    }

    @Test
    void evaluate_savesAlertAndSendsEmail_whenBothConditionsCritical() {
        WeatherReading reading = readingOf(36.0, 70);

        service.evaluate(reading);

        verify(alertRepository, times(2)).save(any(Alert.class));
        verify(emailNotificationService, times(1)).sendAlertEmail(any(WeatherReading.class), any(String.class));
    }

    @Test
    void evaluate_doesNothing_whenOnlyOneConditionCritical() {
        WeatherReading reading = readingOf(36.0, 40);

        service.evaluate(reading);

        verify(alertRepository, never()).save(any(Alert.class));
        verify(emailNotificationService, never()).sendAlertEmail(any(WeatherReading.class), any(String.class));
    }

    private WeatherReading readingOf(double temperature, int humidity) {
        return new WeatherReading("Buenos Aires", temperature, humidity, "Clear", LocalDateTime.now());
    }
}
