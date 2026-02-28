package com.iprody.listener;

import com.iprody.dto.message.AppointmentCreationStatus;
import com.iprody.dto.message.AppointmentCreationStatusMessage;
import com.iprody.enums.AppointmentStatus;
import com.iprody.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.EnumSet;

/**
 * Класс слушателя сообщений о статусе создания записи на прием.
 * Обрабатывает сообщения из Kafka и обновляет статус записи в системе.
 */
@RequiredArgsConstructor
@Slf4j
@Component
public class AppointmentCreationStatusListener {

    /**
     * Набор статусов ошибок, при которых происходит отмена записи.
     */
    private static final EnumSet<AppointmentCreationStatus> ERROR_STATUS =
        EnumSet.of(AppointmentCreationStatus.TIME_UNAVAILABLE, AppointmentCreationStatus.INSURANCE_CONFIRMATION_ERROR);

    private final AppointmentService appointmentService;

    /**
     * Метод, слушающий сообщения из Kafka о статусе создания записи.
     * Обрабатывает сообщение и обновляет статус записи в зависимости от полученного статуса.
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
        AppointmentCreationStatus messageStatus = message.status();

        if (messageStatus == AppointmentCreationStatus.TIME_RESERVED) {
            appointmentService.changeAppointmentStatus(message.appointmentId(), AppointmentStatus.TIME_BOOKED);
            log.info("Received status message '%s' and changed appointment status to '%s'"
                .formatted(messageStatus, AppointmentStatus.TIME_BOOKED));

        } else if (messageStatus == AppointmentCreationStatus.INSURANCE_CONFIRMATION_CREATED) {
            appointmentService.changeAppointmentStatus(message.appointmentId(), AppointmentStatus.BOOKED);
            log.info("Received status message '%s' and changed appointment status to '%s'"
                .formatted(messageStatus, AppointmentStatus.BOOKED));

        } else if (ERROR_STATUS.contains(messageStatus)) {
            appointmentService.cancelAppointment(message.appointmentId());
            log.info("Received status message '%s' and cancelled appointment".formatted(messageStatus));
        }

        ack.acknowledge();
    }
}
