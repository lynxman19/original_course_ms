package com.iprody.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iprody.dto.message.AppointmentCreationStatus;
import com.iprody.dto.message.AppointmentCreationStatusMessage;
import com.iprody.dto.request.AppointmentRequest;
import com.iprody.entity.Appointment;
import com.iprody.entity.async.AsyncMessage;
import com.iprody.enums.AppointmentStatus;
import com.iprody.enums.AsyncMessageStatus;
import com.iprody.enums.AsyncMessageType;
import com.iprody.repository.AppointmentRepository;
import com.iprody.service.AppointmentService;
import com.iprody.service.AsyncMessageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository repository;
    private final ObjectMapper objectMapper;
    private final AsyncMessageService asyncMessageService;

    @Value("${kafka.service.appointment.appointment-creation-status-topic}")
    private String appointmentCreationStatusTopic;

    @Transactional
    @Override
    public Optional<Appointment> createAppointment(AppointmentRequest request) {
        log.info("Creating appointment for doctorId={}, patientName={}, time={}", request.doctorId(), request.patientName(), request.appointmentTime());
        Appointment appointment = createAndSaveAppointment(request);
        createAndSaveAppointmentCreationStatusMessage(appointment, AppointmentCreationStatus.DRAFT);

        return Optional.of(appointment);
    }

    private Appointment createAndSaveAppointment(AppointmentRequest request) {
        Appointment appointment = Appointment.builder()
            .doctorId(request.doctorId())
            .patientName(request.patientName())
            .appointmentTime(request.appointmentTime())
            .status(AppointmentStatus.PROCESSING)
            .build();

        Appointment savedAppointment = repository.save(appointment);
        log.debug("Saved appointment with id={}", savedAppointment.getId());
        return savedAppointment;
    }

    private void createAndSaveAppointmentCreationStatusMessage(Appointment appointment,
                                                               AppointmentCreationStatus status) {
        try {
            var bookedMessage = AppointmentCreationStatusMessage.builder()
                .appointmentId(appointment.getId())
                .appointmentTime(appointment.getAppointmentTime())
                .patientName(appointment.getPatientName())
                .doctorId(appointment.getDoctorId())
                .status(status)
                .build();

            AsyncMessage asyncMessage = AsyncMessage.builder()
                .id(UUID.randomUUID().toString())
                .topic(appointmentCreationStatusTopic)
                .value(objectMapper.writeValueAsString(bookedMessage))
                .type(AsyncMessageType.OUTBOX)
                .status(AsyncMessageStatus.CREATED)
                .build();

            asyncMessageService.saveMessage(asyncMessage);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    @Override
    public void changeAppointmentStatus(UUID appointmentId,
                                        AppointmentStatus newStatus) {
        log.info("Changing status for appointmentId={} to={}", appointmentId, newStatus);
        Appointment appointment = repository.findById(appointmentId).orElseThrow(EntityNotFoundException::new);
        appointment.setStatus(newStatus);
        repository.save(appointment);
        log.info("Updated appointment status for id={}", appointmentId);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Appointment> getById(String id) {
        return repository.findById(UUID.fromString(id));
    }
}