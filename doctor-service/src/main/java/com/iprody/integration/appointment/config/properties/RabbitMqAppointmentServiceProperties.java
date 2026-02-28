package com.iprody.integration.appointment.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rabbitmq.service.appointment")
public record RabbitMqAppointmentServiceProperties(
    String exchangeResponseName,
    String queueResponseName,
    String queueRequestName
) {
}
