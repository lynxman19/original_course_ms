package com.iprody.service.impl;

import com.iprody.entity.Doctor;
import com.iprody.entity.TimeSlot;
import com.iprody.integration.appointment.dto.message.AppointmentCreationStatus;
import com.iprody.integration.appointment.dto.message.AppointmentCreationStatusMessage;
import com.iprody.repository.TimeSlotRepository;
import com.iprody.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final TimeSlotRepository timeSlotRepository;
    private final KafkaTemplate<String, AppointmentCreationStatusMessage> kafkaTemplate;

    @Value("${kafka.service.appointment.appointment-creation-status-topic}")
    private String appointmentCreationStatusTopic;

    @Transactional
    @Override
    public void reserveSlot(UUID appointmentId,
                            Long doctorId,
                            ZonedDateTime time) {
        Optional<TimeSlot> optionalTimeSlot = timeSlotRepository.findByDoctorIdAndBeginTimeAndReserved(doctorId, time, false);
        boolean reserved;
        String doctorName = null;

        if (optionalTimeSlot.isPresent()) {
            TimeSlot timeSlot = optionalTimeSlot.get();
            timeSlot.setReserved(true);
            timeSlot.setAppointmentId(appointmentId);
            timeSlotRepository.save(timeSlot);
            reserved = true;
            doctorName = timeSlot.getDoctor().getName();
        } else {
            reserved = false;
        }

        sendStatusMessage(appointmentId, reserved, doctorName);
    }

    private void sendStatusMessage(UUID appointmentId,
                                   boolean reserved,
                                   String doctorName) {
        var statusMessage = AppointmentCreationStatusMessage.builder()
            .appointmentId(appointmentId)
            .status(reserved ? AppointmentCreationStatus.TIME_RESERVED : AppointmentCreationStatus.TIME_UNAVAILABLE)
            .doctorName(doctorName)
            .build();

        kafkaTemplate.send(appointmentCreationStatusTopic, statusMessage);
    }

    @Override
    public void deleteReservationByAppointmentId(UUID appointmentId) {
        timeSlotRepository.deleteByAppointmentId(appointmentId);
    }

    @Override
    public Doctor getDoctorDetailsByAppointmentId(String appointmentId) {
        return timeSlotRepository.findByAppointmentId(UUID.fromString(appointmentId))
            .map(TimeSlot::getDoctor)
            .orElseThrow();
    }
}