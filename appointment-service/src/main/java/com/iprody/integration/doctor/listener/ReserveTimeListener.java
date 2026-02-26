package com.iprody.integration.doctor.listener;

import com.iprody.integration.doctor.dto.response.ReserveResponseMessage;
import com.iprody.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Класс слушателя очереди сообщений RabbitMQ для обработки ответов о резервировании времени.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReserveTimeListener {

    private final AppointmentService appointmentService;

    /**
     * Обработчик сообщений из очереди RabbitMQ.
     * Обновляет статус записи на прием на основе полученного сообщения.
     *
     * @param response сообщение о резервировании времени
     */
    @RabbitListener(queues = "${rabbitmq.service.doctor.queue-response-name}")
    public void handle(ReserveResponseMessage response) {
        log.info("Received reservation response: appointmentId={}, reserved={}", response.appointmentId(), response.reserved());
        appointmentService.changeAppointmentStatus(response.appointmentId(), response.reserved());
        log.info("Successfully updated appointment status for appointmentId={}", response.appointmentId());
    }
}