package com.iprody.integration.insurance.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.iprody.integration.insurance.dto.response.InsuranceConfirmationCreatedResponseMessage;
import com.iprody.listener.IdempotentKafkaListener;
import com.iprody.service.AsyncMessageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
@Slf4j
public class InsuranceConfirmationCreatedListener extends IdempotentKafkaListener<InsuranceConfirmationCreatedResponseMessage> {

    public InsuranceConfirmationCreatedListener(AsyncMessageService asyncMessageService,
                                                JsonMapper mapper) {
        super(asyncMessageService, mapper);
    }

    @KafkaListener(
        topics = "${kafka.service.insurance.insurance-confirmation-topic}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    @Override
    public void consume(ConsumerRecord<String, InsuranceConfirmationCreatedResponseMessage> consumerRecord,
                        InsuranceConfirmationCreatedResponseMessage message,
                        Acknowledgment ack) throws JsonProcessingException {
        super.consume(consumerRecord, message, ack);
    }

    @Override
    @Transactional
    public void processConsumedMessage(InsuranceConfirmationCreatedResponseMessage message) {
        log.info("Consumed insurance confirmation created response message: " + message);
    }
}