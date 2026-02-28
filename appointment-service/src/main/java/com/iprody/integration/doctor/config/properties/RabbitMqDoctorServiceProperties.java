package com.iprody.integration.doctor.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rabbitmq.service.doctor")
public record RabbitMqDoctorServiceProperties(
    String exchangeRequestName,
    String queueRequestName
) {
}
