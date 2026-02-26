package com.iprody.integration.doctor.config;

import com.iprody.integration.doctor.config.properties.RabbitMqDoctorServiceProperties;
import com.iprody.integration.doctor.dto.request.ReserveRequestMessage;
import com.iprody.integration.doctor.dto.response.ReserveResponseMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * Конфигурационный класс для настройки RabbitMQ для сервиса доктора.
 */
@Configuration
@RequiredArgsConstructor
public class RabbitMqDoctorServiceConfig {

    private final RabbitMqDoctorServiceProperties properties;

    /**
     * Создает очередь для запросов резервирования времени.
     *
     * @return очередь
     */
    @Bean
    public Queue reserveTimeRequestQueue() {
        return QueueBuilder.durable(properties.queueRequestName())
            .build();
    }

    /**
     * Создает прямой обменник для запросов резервирования.
     *
     * @return обменник
     */
    @Bean
    public DirectExchange reserveTimeRequestExchange() {
        return new DirectExchange(properties.exchangeRequestName());
    }

    /**
     * Создает связывание между очередью и обменником.
     *
     * @param reserveTimeRequestQueue    очередь
     * @param reserveTimeRequestExchange обменник
     * @return связывание
     */
    @Bean
    public Binding queueBinding(Queue reserveTimeRequestQueue,
                                DirectExchange reserveTimeRequestExchange) {
        return BindingBuilder
            .bind(reserveTimeRequestQueue)
            .to(reserveTimeRequestExchange)
            .with(properties.queueRequestName());
    }

    /**
     * Настраивает шаблон RabbitTemplate с JSON-конвертером.
     *
     * @param connectionFactory фабрика соединений
     * @return настроенный RabbitTemplate
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonConverter());
        return rabbitTemplate;
    }

    /**
     * Создает фабрику слушателей с JSON-конвертером.
     *
     * @param connectionFactory фабрика соединений
     * @return фабрика слушателей
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonConverter());
        factory.setDefaultRequeueRejected(false);
        factory.setAutoStartup(true);
        return factory;
    }

    /**
     * Создает JSON-конвертер сообщений с маппингом классов.
     *
     * @return JSON-конвертер
     */
    @Bean
    public JacksonJsonMessageConverter jsonConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setClassMapper(classMapper());
        converter.getJavaTypeMapper().addTrustedPackages("com.iprody", "java");
        return converter;
    }

    /**
     * Создает маппер классов для JSON-конвертера.
     *
     * @return маппер классов
     */
    @Bean
    public DefaultClassMapper classMapper() {
        DefaultClassMapper classMapper = new DefaultClassMapper();
        Map<String, Class<?>> idClassMapping = new HashMap<>();

        idClassMapping.put("reserve-request", ReserveRequestMessage.class);
        idClassMapping.put("reserve-response", ReserveResponseMessage.class);

        classMapper.setIdClassMapping(idClassMapping);
        return classMapper;
    }
}