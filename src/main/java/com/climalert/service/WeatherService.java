package com.climalert.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.climalert.client.WeatherApiClient;
import com.climalert.client.dto.WeatherApiResponse;
import com.climalert.model.WeatherReading;
import com.climalert.repository.WeatherReadingRepository;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);
    private static final DateTimeFormatter LAST_UPDATED_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final WeatherApiClient weatherApiClient;
    private final WeatherReadingRepository weatherReadingRepository;

    public WeatherService(WeatherApiClient weatherApiClient,
                           WeatherReadingRepository weatherReadingRepository) {
        this.weatherApiClient = weatherApiClient;
        this.weatherReadingRepository = weatherReadingRepository;
    }

    public void fetchAndStoreWeather() {
        try {
            WeatherApiResponse response = weatherApiClient.fetchCurrentWeather();
            WeatherReading reading = toEntity(response);
            weatherReadingRepository.save(reading);
            log.info("Lectura climatica guardada: temp={}C humedad={}%", reading.getTemperatureCelsius(),
                    reading.getHumidityPercent());
        } catch (Exception ex) {
            log.error("Fallo al obtener/guardar datos climaticos", ex);
        }
    }

    private WeatherReading toEntity(WeatherApiResponse response) {
        LocalDateTime observedAt = LocalDateTime.parse(response.getCurrent().getLastUpdated(), LAST_UPDATED_FORMAT);
        return new WeatherReading(
                response.getLocation().getName(),
                response.getCurrent().getTempC(),
                response.getCurrent().getHumidity(),
                response.getCurrent().getCondition() != null ? response.getCurrent().getCondition().getText() : null,
                observedAt
        );
    }
}
