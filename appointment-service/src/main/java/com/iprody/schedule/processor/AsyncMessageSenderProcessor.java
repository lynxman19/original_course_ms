package com.iprody.schedule.processor;

import com.iprody.entity.async.AsyncMessage;
import com.iprody.exception.SendingAsyncMessageException;
import com.iprody.integration.insurance.dto.request.AppointmentBookedRequestMessage;
import com.iprody.service.AsyncMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Класс для обработки и отправки асинхронных сообщений через Kafka.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AsyncMessageSenderProcessor {

    private final AsyncMessageService asyncMessageService;
    private final KafkaTemplate<String, AppointmentBookedRequestMessage> kafkaTemplate;
    private final JsonMapper mapper;

    /**
     * Отправляет асинхронное сообщение через Kafka и обновляет его статус.
     * Оборачивается в транзакцию для обеспечения атомарности.
     *
     * @param message сообщение, которое необходимо отправить
     */
    @Transactional
    public void sendMessage(AsyncMessage message) {
        try {
            var reqMessage = mapper.readValue(message.getValue(), AppointmentBookedRequestMessage.class);

            kafkaTemplate.send(message.getTopic(), message.getId().getId(), reqMessage)
                .exceptionally(e -> {
                    throw new SendingAsyncMessageException("Error on sending message '%s'".formatted(message), e);
                })
                .get();

            asyncMessageService.markAsSent(message);
        } catch (Exception e) {
            throw new SendingAsyncMessageException("Error on sending message '%s'".formatted(message), e);
        }
    }
}