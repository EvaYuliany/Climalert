package com.climalert.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "alert")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "weather_reading_id", nullable = false)
    private WeatherReading weatherReading;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime triggeredAt;

    @Column(nullable = false)
    private boolean notificationSent;

    public Alert() {
    }

    public Alert(WeatherReading weatherReading, String reason) {
        this.weatherReading = weatherReading;
        this.reason = reason;
    }

    @PrePersist
    void onCreate() {
        this.triggeredAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public WeatherReading getWeatherReading() {
        return weatherReading;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getTriggeredAt() {
        return triggeredAt;
    }

    public boolean isNotificationSent() {
        return notificationSent;
    }

    public void setNotificationSent(boolean notificationSent) {
        this.notificationSent = notificationSent;
    }
}
