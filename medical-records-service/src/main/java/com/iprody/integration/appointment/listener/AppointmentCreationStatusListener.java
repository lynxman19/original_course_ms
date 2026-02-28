package com.iprody.integration.appointment.listener;

import com.iprody.entity.MedicalRecord;
import com.iprody.integration.appointment.dto.AppointmentCreationStatus;
import com.iprody.integration.appointment.dto.AppointmentCreationStatusMessage;
import com.iprody.repository.MedicalRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.Date;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
@Component
public class AppointmentCreationStatusListener {

    private final MedicalRecordRepository medicalRecordRepository;
    private final JsonMapper mapper;

    /**
     * Метод для обработки сообщений из Kafka топика о статусе создания записи на прием.
     * Создает комплексный объект MedicalRecord, содержащий в себе всю информацию о записи
     *
     * @param messageStr - сообщение в виде строки JSON
     * @param ack        - объект для ручного подтверждения обработки сообщения
     */
    @KafkaListener(
        topics = "${kafka.service.appointment.appointment-creation-status-topic}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    @Transactional
    public void consume(String messageStr,
                        Acknowledgment ack) {
        log.info("Received message from Kafka: {}", messageStr);

        var message = mapper.readValue(messageStr, AppointmentCreationStatusMessage.class);
        log.debug("Parsing completed. Message: {}", message);

        UUID appointmentId = message.appointmentId();
        AppointmentCreationStatus status = message.status();
        MedicalRecord medicalRecord;

        if (status == AppointmentCreationStatus.DRAFT) {
            medicalRecord = MedicalRecord.builder()
                .id(appointmentId.toString())
                .appointmentTime(Date.from(message.appointmentTime().toInstant()))
                .patientName(message.patientName())
                .status(status.name())
                .build();
            log.info("Created new MedicalRecord for DRAFT with ID: {}", medicalRecord.getId());
        } else {
            medicalRecord = medicalRecordRepository.findById(appointmentId.toString())
                .orElseThrow(() -> {
                    String errorMsg = "MedicalRecord not found with ID: " + appointmentId;
                    log.error(errorMsg);
                    return new RuntimeException(errorMsg);
                });
            log.info("Updating MedicalRecord with ID: {}", medicalRecord.getId());

            if (status == AppointmentCreationStatus.TIME_RESERVED) {
                medicalRecord.setDoctorName(message.doctorName());
                log.info("Updated doctorName: {}", message.doctorName());
            } else if (status == AppointmentCreationStatus.INSURANCE_CONFIRMATION_CREATED) {
                medicalRecord.setInsuranceAmount(message.insuranceAmount());
                log.info("Updated insuranceAmount: {}", message.insuranceAmount());
            }

            medicalRecord.setStatus(status.name());
            log.info("Status updated to: {}", status.name());
        }

        medicalRecordRepository.save(medicalRecord);
        log.info("MedicalRecord with ID {} has been saved", medicalRecord.getId());

        ack.acknowledge();
        log.info("Message acknowledged");
    }
}