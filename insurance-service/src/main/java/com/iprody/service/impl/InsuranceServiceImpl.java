package com.iprody.service.impl;

import com.iprody.entity.InsuranceConfirmation;
import com.iprody.enums.InsuranceStatus;
import com.iprody.integration.appointment.dto.response.InsuranceConfirmationCreatedResponseMessage;
import com.iprody.repository.InsuranceConfirmationRepository;
import com.iprody.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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

        sendMessage(appointmentId, confirmation);
        return confirmation;
    }

    private void sendMessage(UUID appointmentId,
                             InsuranceConfirmation confirmation) {
        var responseMessage = new InsuranceConfirmationCreatedResponseMessage(appointmentId, confirmation.getId());

        // Заголовок с идемпотентным ключем
        RecordHeader header = new RecordHeader("X-Idempotency-Key", UUID.randomUUID().toString().getBytes());

        // Используйте для тестирования повторных запросов
//        RecordHeader header = new RecordHeader("X-Idempotency-Key", "aa3c1973-9ef4-4f04-b487-f55d714faa8b".getBytes());

        // Создаем ProducerRecord для полной кастомизации отправки сообщения в Kafka
        var producerRecord = new ProducerRecord<String, InsuranceConfirmationCreatedResponseMessage>(
            insuranceConfirmationTopic, null, null, null, responseMessage, List.of(header));
        kafkaTemplate.send(producerRecord);
        log.info("Sent insurance confirmation creation message to Kafka for ID: {}", confirmation.getId());
    }
}