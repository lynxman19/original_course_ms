package com.iprody.integration.appointment.listener;

import com.iprody.integration.appointment.dto.message.AppointmentCreationStatus;
import com.iprody.integration.appointment.dto.message.AppointmentCreationStatusMessage;
import com.iprody.service.DoctorService;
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

    private final DoctorService doctorService;

    /**
     * Метод, слушающий сообщения из Kafka о статусе создания записи.
     * Обрабатывает сообщение и бронирует/удаляет бронирование в зависимости от полученного статуса.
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

        if (message.status() == AppointmentCreationStatus.DRAFT) {
            doctorService.reserveSlot(message.appointmentId(), message.doctorId(), message.appointmentTime());
            log.info("Time slot is reserved for appointment = " + message.appointmentId());

        } else if (message.status() == AppointmentCreationStatus.CANCEL) {

            doctorService.deleteReservationByAppointmentId(message.appointmentId());
            log.info("Time slot is deleted for appointment = " + message.appointmentId());
        }

        ack.acknowledge();
    }
}
