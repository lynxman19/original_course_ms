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

/**
 * Класс слушателя сообщений о статусе создания записи на прием.
 * Обрабатывает сообщения из Kafka и обновляет статус записи в системе.
 */
@RequiredArgsConstructor
@Slf4j
@Component
public class AppointmentCreationStatusListener {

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

        if (messageStatus == AppointmentCreationStatus.BOOKED) {
            appointmentService.changeAppointmentStatus(message.appointmentId(), AppointmentStatus.BOOKED);
            log.info("Received status message '%s' and changed appointment status to '%s'"
                .formatted(messageStatus, AppointmentStatus.BOOKED));

        } else if (messageStatus == AppointmentCreationStatus.CANCEL) {
            appointmentService.changeAppointmentStatus(message.appointmentId(), AppointmentStatus.CANCELLED);
            log.info("Received status message '%s' and cancelled appointment".formatted(messageStatus));
        }

        ack.acknowledge();
    }
}
