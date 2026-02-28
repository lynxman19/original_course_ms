package com.iprody.integration.appointment.listener;

import com.iprody.integration.appointment.dto.request.TimeslotReservationRequestMessage;
import com.iprody.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TimeslotCommandListener {

    private final DoctorService doctorService;

    @KafkaListener(
        topics = "${kafka.service.doctor.timeslot-reserve-request-topic}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeReservationRequest(TimeslotReservationRequestMessage message) {
        log.info("Received timeslot reservation request for appointmentId: {}, doctorId: {}, appointmentTime: {}",
            message.appointmentId(), message.doctorId(), message.appointmentTime());
        doctorService.reserveSlot(message.appointmentId(), message.doctorId(), message.appointmentTime());
    }

    @KafkaListener(
        topics = "${kafka.service.doctor.timeslot-release-request-topic}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeReleaseRequest(TimeslotReservationRequestMessage message) {
        log.info("Received timeslot release request for appointmentId: {}", message.appointmentId());
        doctorService.deleteReservationByAppointmentId(message.appointmentId());
    }
}