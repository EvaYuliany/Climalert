package com.climalert.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.climalert.model.Alert;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByWeatherReadingIdOrderByTriggeredAtDesc(Long weatherReadingId);
}
