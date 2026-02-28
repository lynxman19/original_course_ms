package com.iprody.service.impl;

import com.iprody.dto.request.AppointmentRequest;
import com.iprody.entity.Appointment;
import com.iprody.entity.async.AsyncMessage;
import com.iprody.enums.AppointmentStatus;
import com.iprody.enums.AsyncMessageStatus;
import com.iprody.enums.AsyncMessageType;
import com.iprody.integration.doctor.config.properties.RabbitMqDoctorServiceProperties;
import com.iprody.integration.doctor.dto.request.ReserveRequestMessage;
import com.iprody.integration.insurance.dto.request.AppointmentBookedRequestMessage;
import com.iprody.repository.AppointmentRepository;
import com.iprody.service.AppointmentService;
import com.iprody.service.AsyncMessageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final RabbitMqDoctorServiceProperties props;
    private final JsonMapper mapper;

    private final AsyncMessageService asyncMessageService;

    @Value("${kafka.service.insurance.appointment-booked-topic}")
    private String appointmentBookedTopic;

    @Transactional
    @Override
    public Optional<Appointment> createAppointment(AppointmentRequest request) {
        log.info("Creating appointment for doctorId={}, patientName={}, time={}", request.doctorId(), request.patientName(), request.appointmentTime());
        Appointment appointment = createAndSaveAppointment(request);
        sendReservationMessage(appointment);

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

    private void sendReservationMessage(Appointment appointment) {
        ReserveRequestMessage requestMessage = ReserveRequestMessage.builder()
            .appointmentId(appointment.getId())
            .time(appointment.getAppointmentTime())
            .doctorId(appointment.getDoctorId())
            .build();

        rabbitTemplate.convertAndSend(
            props.exchangeRequestName(),
            props.queueRequestName(),
            requestMessage
        );
        log.info("Sent reservation request for appointmentId={}", appointment.getId());
    }

    @Transactional
    @Override
    public void changeAppointmentStatus(UUID appointmentId,
                                        boolean reserved) {
        AppointmentStatus newStatus = reserved ? AppointmentStatus.BOOKED : AppointmentStatus.CANCELLED;
        log.info("Changing status for appointmentId={} to={}", appointmentId, newStatus);
        Appointment appointment = repository.findById(appointmentId).orElseThrow(EntityNotFoundException::new);
        appointment.setStatus(newStatus);
        repository.save(appointment);
        log.info("Updated appointment status for id={}", appointmentId);

        if (newStatus == AppointmentStatus.BOOKED) {
            createAndSaveAppointmentBookedMessage(appointment);
        }
    }

    private void createAndSaveAppointmentBookedMessage(Appointment appointment) {
        var bookedMessage = new AppointmentBookedRequestMessage(appointment.getId());

        AsyncMessage asyncMessage = AsyncMessage.builder()
            .id(UUID.randomUUID().toString())
            .topic(appointmentBookedTopic)
            .value(mapper.writeValueAsString(bookedMessage))
            .type(AsyncMessageType.OUTBOX)
            .status(AsyncMessageStatus.CREATED)
            .build();

        asyncMessageService.saveMessage(asyncMessage);
    }
}