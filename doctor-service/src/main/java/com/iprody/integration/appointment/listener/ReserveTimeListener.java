package com.iprody.integration.appointment.listener;

import com.iprody.integration.appointment.config.properties.RabbitMqAppointmentServiceProperties;
import com.iprody.integration.appointment.dto.request.ReserveRequestMessage;
import com.iprody.integration.appointment.dto.response.ReserveResponseMessage;
import com.iprody.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Слушатель сообщений для резервирования времени приёма.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReserveTimeListener {

    private final DoctorService doctorService;
    private final RabbitTemplate rabbitTemplate;
    private final RabbitMqAppointmentServiceProperties properties;

    /**
     * Обрабатывает входящее сообщение с запросом резервирования.
     *
     * @param request сообщение с данными резервирования
     */
    @RabbitListener(queues = "${rabbitmq.service.appointment.queue-request-name}")
    public void handle(ReserveRequestMessage request) {
        log.info("Received reservation request: appointmentId={}, doctorId={}, time={}", request.appointmentId(), request.doctorId(), request.time());
        // Вызов сервиса для резервирования слота
        boolean reserved = doctorService.reserveSlot(request.doctorId(), request.time());
        log.info("Reservation result for appointmentId={}: reserved={}", request.appointmentId(), reserved);

        // Отправка ответа с результатом резервирования
        ReserveResponseMessage response = new ReserveResponseMessage(reserved, request.appointmentId(), request.doctorId(), request.time());
        rabbitTemplate.convertAndSend(
            properties.exchangeResponseName(),
            properties.queueResponseName(),
            response
        );
        log.info("Sent reservation response for appointmentId={}", request.appointmentId());
    }
}