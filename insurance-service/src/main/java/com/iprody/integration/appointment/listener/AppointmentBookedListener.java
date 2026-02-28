package com.iprody.integration.appointment.listener;

import com.iprody.entity.InsuranceConfirmation;
import com.iprody.integration.appointment.dto.request.AppointmentBookedRequestMessage;
import com.iprody.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * Класс слушателя Kafka для обработки сообщений о забронированных встречах.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AppointmentBookedListener {

    private final InsuranceService insuranceService;

    /**
     * Метод обработки сообщения о бронировании встречи из Kafka.
     *
     * @param consumerRecord исходное сообщение Kafka
     * @param message        DTO с данными о забронированной встрече
     * @param ack            механизм подтверждения обработки сообщения
     */
    @KafkaListener(
        topics = "${kafka.service.appointment.appointment-booked-topic}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(ConsumerRecord<String, AppointmentBookedRequestMessage> consumerRecord,
                        AppointmentBookedRequestMessage message,
                        Acknowledgment ack) {
        log.info("Received appointment booking message with ID: {}", message.appointmentId());
        InsuranceConfirmation confirmation = insuranceService.createConfirmation(message.appointmentId());
        log.info("Created insurance confirmation with ID: {}", confirmation.getId());

        ack.acknowledge();
        log.info("Appointment message successfully processed and acknowledged");
    }
}