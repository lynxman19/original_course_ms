package com.iprody.integration.appointment.listener;

import com.iprody.integration.appointment.dto.message.AppointmentCreationStatus;
import com.iprody.integration.appointment.dto.message.AppointmentCreationStatusMessage;
import com.iprody.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * Класс слушателя сообщений о статусе создания записи на прием.
 * Обрабатывает сообщения из Kafka и обновляет статус записи в системе.
 */
@RequiredArgsConstructor
@Slf4j
@Component
public class AppointmentCreationStatusListener {

    private final InsuranceService insuranceService;

    /**
     * Метод, слушающий сообщения из Kafka о статусе создания записи.
     * Обрабатывает сообщение и создает страховое подтверждение (или удаляет его) в зависимости от полученного статуса.
     *
     * @param message Полученное сообщение с информацией о статусе
     * @param ack     Объект для подтверждения обработки сообщения
     */
    @KafkaListener(
        topics = "${kafka.service.appointment.appointment-creation-status-topic}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(AppointmentCreationStatusMessage message,
                        Acknowledgment ack) {

        if (message.status() == AppointmentCreationStatus.TIME_RESERVED) {
            insuranceService.createConfirmation(message.appointmentId());
            log.info("Insurance confirmation is created for appointment = " + message.appointmentId());

        } else if (message.status() == AppointmentCreationStatus.CANCEL) {
            insuranceService.deleteConfirmationByAppointmentId(message.appointmentId());
            log.info("Insurance confirmation is deleted for appointment = " + message.appointmentId());
        }

        ack.acknowledge();
    }
}
