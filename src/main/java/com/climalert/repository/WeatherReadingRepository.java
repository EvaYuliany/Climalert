package com.climalert.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.climalert.model.WeatherReading;

public interface WeatherReadingRepository extends JpaRepository<WeatherReading, Long> {

    Optional<WeatherReading> findFirstByOrderByObservedAtDesc();
}
