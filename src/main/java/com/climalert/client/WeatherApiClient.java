package com.climalert.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.climalert.client.dto.WeatherApiResponse;
import com.climalert.config.WeatherApiProperties;

@Component
public class WeatherApiClient {

    private final RestClient weatherApiRestClient;
    private final WeatherApiProperties weatherApiProperties;

    public WeatherApiClient(RestClient weatherApiRestClient, WeatherApiProperties weatherApiProperties) {
        this.weatherApiRestClient = weatherApiRestClient;
        this.weatherApiProperties = weatherApiProperties;
    }

    public WeatherApiResponse fetchCurrentWeather() {
        return weatherApiRestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/current.json")
                        .queryParam("key", weatherApiProperties.getKey())
                        .queryParam("q", weatherApiProperties.getLocation())
                        .queryParam("aqi", "no")
                        .build())
                .retrieve()
                .body(WeatherApiResponse.class);
    }
}
