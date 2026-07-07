package com.climalert.controller;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.climalert.service.WeatherService;

@Component
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @Scheduled(fixedRateString = "${climalert.scheduling.weather-fetch-rate-ms:300000}")
    public void fetchAndStoreWeather() {
        weatherService.fetchAndStoreWeather();
    }
}
