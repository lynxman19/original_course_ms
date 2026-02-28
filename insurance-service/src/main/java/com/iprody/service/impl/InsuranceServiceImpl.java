package com.iprody.service.impl;

import com.iprody.entity.InsuranceConfirmation;
import com.iprody.enums.InsuranceStatus;
import com.iprody.integration.appointment.dto.response.InsuranceConfirmationCreatedResponseMessage;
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
    private final KafkaTemplate<String, InsuranceConfirmationCreatedResponseMessage> kafkaTemplate;

    @Value("${kafka.service.appointment.insurance-confirmation-topic}")
    private String insuranceConfirmationTopic;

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

        var responseMessage = new InsuranceConfirmationCreatedResponseMessage(appointmentId, confirmation.getId());
        kafkaTemplate.send(insuranceConfirmationTopic, confirmation.getId().toString(), responseMessage);
        log.info("Sent insurance confirmation creation message to Kafka for ID: {}", confirmation.getId());

        return confirmation;
    }
}