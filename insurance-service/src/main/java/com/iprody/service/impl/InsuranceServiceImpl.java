package com.iprody.service.impl;

import com.iprody.entity.InsuranceConfirmation;
import com.iprody.enums.InsuranceStatus;
import com.iprody.integration.appointment.dto.message.AppointmentCreationStatus;
import com.iprody.integration.appointment.dto.message.AppointmentCreationStatusMessage;
import com.iprody.repository.InsuranceConfirmationRepository;
import com.iprody.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
@Service
public class InsuranceServiceImpl implements InsuranceService {

    private final InsuranceConfirmationRepository confirmationRepository;
    private final KafkaTemplate<String, AppointmentCreationStatusMessage> kafkaTemplate;

    @Value("${kafka.service.appointment.appointment-creation-status-topic}")
    private String appointmentCreationStatusTopic;

    /**
     * Создает страховое подтверждение и отправляет сообщение в Kafka.
     *
     * @param appointmentId идентификатор встречи
     * @return созданное страховое подтверждение
     */
    @Transactional
    @Override
    public InsuranceConfirmation createConfirmation(UUID appointmentId) {
        log.info("Starting creation of insurance confirmation for appointment ID: {}", appointmentId);
        var confirmation = InsuranceConfirmation.builder()
            .appointmentId(appointmentId)
            .status(InsuranceStatus.NOT_CONFIRMED)
            .build();
        confirmationRepository.save(confirmation);
        log.info("Insurance confirmation created with ID: {}", confirmation.getId());

        sendStatusMessage(appointmentId);
        return confirmation;
    }

    private void sendStatusMessage(UUID appointmentId) {
        var statusMessage = AppointmentCreationStatusMessage.builder()
            .appointmentId(appointmentId)
            .status(AppointmentCreationStatus.INSURANCE_CONFIRMATION_CREATED)
            .build();

        kafkaTemplate.send(appointmentCreationStatusTopic, statusMessage);
        log.info("Sent insurance confirmation creation message to Kafka for appointment ID: {}", appointmentId);
    }

    @Override
    public void deleteConfirmationByAppointmentId(UUID appointmentId) {
        confirmationRepository.deleteByAppointmentId(appointmentId);
    }
}