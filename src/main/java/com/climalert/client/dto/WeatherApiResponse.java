package com.climalert.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherApiResponse {

    private LocationDto location;
    private CurrentWeatherDto current;

    public LocationDto getLocation() {
        return location;
    }

    public void setLocation(LocationDto location) {
        this.location = location;
    }

    public CurrentWeatherDto getCurrent() {
        return current;
    }

    public void setCurrent(CurrentWeatherDto current) {
        this.current = current;
    }
}
