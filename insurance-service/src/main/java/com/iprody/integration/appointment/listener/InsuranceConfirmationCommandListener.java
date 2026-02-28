package com.iprody.integration.appointment.listener;

import com.iprody.integration.appointment.dto.request.InsuranceConfirmationRequestMessage;
import com.iprody.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InsuranceConfirmationCommandListener {

    private final InsuranceService insuranceService;

    @KafkaListener(
        topics = "${kafka.service.insurance.confirmation-create-request}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeReservationRequest(InsuranceConfirmationRequestMessage message) {
        log.info("Received insurance confirmation creation request for appointmentId: {}", message.appointmentId());
        insuranceService.createConfirmation(message.appointmentId());
    }

    @KafkaListener(
        topics = "${kafka.service.insurance.confirmation-delete-request}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeReleaseRequest(InsuranceConfirmationRequestMessage message) {
        log.info("Received insurance confirmation deletion request for appointmentId: {}", message.appointmentId());
        insuranceService.deleteConfirmationByAppointmentId(message.appointmentId());
    }
}