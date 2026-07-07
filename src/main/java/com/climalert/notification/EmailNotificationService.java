package com.climalert.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.climalert.model.WeatherReading;

@Service
public class EmailNotificationService {

    private static final String[] RECIPIENTS = {
            "admin@clima.com", "emergencias@clima.com", "meteorologia@clima.com"
    };

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailNotificationService(JavaMailSender mailSender,
                                     @Value("${spring.mail.username}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendAlertEmail(WeatherReading reading, String reason) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(RECIPIENTS);
        message.setSubject("[Climalert] Alerta climatica - " + reading.getLocation());
        message.setText(buildBody(reading, reason));
        mailSender.send(message);
    }

    private String buildBody(WeatherReading reading, String reason) {
        return """
                Se detecto una condicion climatica critica.

                Motivo: %s

                Detalle del clima:
                Ubicacion: %s
                Fecha/hora observada: %s
                Temperatura: %.1f C
                Humedad: %d %%
                Condicion: %s

                Este es un mensaje automatico de Climalert.
                """.formatted(reason, reading.getLocation(), reading.getObservedAt(),
                reading.getTemperatureCelsius(), reading.getHumidityPercent(), reading.getConditionText());
    }
}
