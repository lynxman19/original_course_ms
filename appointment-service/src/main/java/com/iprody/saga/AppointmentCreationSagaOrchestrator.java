package com.iprody.saga;

import com.iprody.dto.message.AppointmentCreationStatus;
import com.iprody.dto.message.AppointmentCreationStatusMessage;
import com.iprody.integration.doctor.request.TimeslotReservationRequestMessage;
import com.iprody.integration.insurance.request.InsuranceConfirmationRequestMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AppointmentCreationSagaOrchestrator {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(
        topics = "${kafka.service.appointment.appointment-creation-status-topic}",
        groupId = "saga-group"
    )
    public void handleSagaEvents(AppointmentCreationStatusMessage message, Acknowledgment acknowledgment) {
        var appointmentId = message.appointmentId();
        var status = message.status();

        log.info("Received saga event for appointmentId: {}, status: {}", appointmentId, status);

        switch (status) {
            case DRAFT -> {
                log.info("Handling DRAFT status, sending timeslot reservation for appointmentId: {}", appointmentId);
                sendTimeslotReservationMessage(message, appointmentId);
            }

            case TIME_RESERVED -> {
                log.info("Timeslot reserved, sending insurance create message for appointmentId: {}", appointmentId);
                sendInsuranceCreateMessage(appointmentId);
            }

            case TIME_UNAVAILABLE -> {
                log.info("Timeslot unavailable, sending cancel appointment for appointmentId: {}", appointmentId);
                sendCancelAppointmentMessage(appointmentId);
            }

            case INSURANCE_CONFIRMATION_CREATED -> {
                log.info("Insurance confirmed, sending booked appointment message for appointmentId: {}", appointmentId);
                sendBookedAppointmentMessage(appointmentId);
            }

            case INSURANCE_CONFIRMATION_ERROR -> {
                log.warn("Insurance confirmation error for appointmentId: {}, releasing timeslot and cancelling appointment", appointmentId);
                sendReleaseTimeslotMessage(appointmentId);
                sendCancelAppointmentMessage(appointmentId);
            }

            default -> log.warn("Unknown status: {} for appointmentId: {}", status, appointmentId);
        }

        acknowledgment.acknowledge();
    }

    private void sendTimeslotReservationMessage(AppointmentCreationStatusMessage message,
                                                UUID appointmentId) {
        var timeslotReservation = TimeslotReservationRequestMessage.builder()
            .appointmentId(appointmentId)
            .doctorId(message.doctorId())
            .patientName(message.patientName())
            .appointmentTime(message.appointmentTime())
            .build();

        kafkaTemplate.send("doctor.timeslot.reserve.request", timeslotReservation);
    }

    private void sendInsuranceCreateMessage(UUID appointmentId) {
        var insuranceMessage = new InsuranceConfirmationRequestMessage(appointmentId);
        kafkaTemplate.send("insurance.confirmation.create.request", insuranceMessage);
    }

    private void sendCancelAppointmentMessage(UUID appointmentId) {
        var statusMessage = AppointmentCreationStatusMessage.builder()
            .appointmentId(appointmentId)
            .status(AppointmentCreationStatus.CANCEL)
            .build();
        kafkaTemplate.send("appointment.creation.status", statusMessage);
    }

    private void sendBookedAppointmentMessage(UUID appointmentId) {
        var statusMessage = AppointmentCreationStatusMessage.builder()
            .appointmentId(appointmentId)
            .status(AppointmentCreationStatus.BOOKED)
            .build();
        kafkaTemplate.send("appointment.creation.status", statusMessage);
    }

    private void sendReleaseTimeslotMessage(UUID appointmentId) {
        var timeslotReservation = TimeslotReservationRequestMessage.builder()
            .appointmentId(appointmentId)
            .build();
        kafkaTemplate.send("doctor.timeslot.release.request", timeslotReservation);
    }
}