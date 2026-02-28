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

import java.math.BigDecimal;
import java.security.SecureRandom;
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
            .insuranceAmount(BigDecimal.valueOf(Math.abs(new SecureRandom().nextLong(1000))))
            .build();
        confirmationRepository.save(confirmation);
        log.info("Insurance confirmation created with ID: {}", confirmation.getId());

        sendStatusMessage(confirmation);
        return confirmation;
    }

    private void sendStatusMessage(InsuranceConfirmation insuranceConfirmation) {
        UUID appointmentId = insuranceConfirmation.getAppointmentId();

        var statusMessage = AppointmentCreationStatusMessage.builder()
            .appointmentId(appointmentId)
            .insuranceAmount(insuranceConfirmation.getInsuranceAmount())
            .status(AppointmentCreationStatus.INSURANCE_CONFIRMATION_CREATED)
            .build();

        kafkaTemplate.send(appointmentCreationStatusTopic, statusMessage);
        log.info("Sent insurance confirmation creation message to Kafka for appointment ID: {}", appointmentId);
    }

    @Override
    public void deleteConfirmationByAppointmentId(UUID appointmentId) {
        confirmationRepository.deleteByAppointmentId(appointmentId);
    }

    @Transactional(readOnly = true)
    @Override
    public InsuranceConfirmation getInsuranceDetailsByAppointmentId(String appointmentId) {
        return confirmationRepository.findByAppointmentId(UUID.fromString(appointmentId))
            .orElseThrow();
    }
}