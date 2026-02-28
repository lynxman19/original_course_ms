package com.iprody.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * Контроллер для обработки запросов, связанных с деталями записи на приём.
 * Предоставляет объединённую информацию о записи, враче и страховке по ID записи.
 */
@RestController
@RequestMapping("/api/v1/appointment-details")
@RequiredArgsConstructor
public class AppointmentDetailsController {

    // WebClient используется для выполнения асинхронных HTTP-запросов
    private final WebClient webClient;

    /**
     * Обработка GET-запроса для получения полной информации о записи на приём,
     * включая детали записи, врача и страховки.
     *
     * @param appointmentId идентификатор записи на приём
     * @return Mono, содержащий карту с объединёнными данными
     */
    @GetMapping("/{appointmentId}")
    public Mono<Map<String, Object>> getAppointmentDetails(@PathVariable String appointmentId) {
        // Асинхронный запрос для получения данных о записи
        Mono<String> appointmentResult = webClient.get()
            .uri("http://appointment-service/api/v1/appointment/" + appointmentId)
            .retrieve()
            .bodyToMono(String.class);

        // Асинхронный запрос для получения данных о враче, связанного с записью
        Mono<String> doctorResult = webClient.get()
            .uri("http://doctor-service/api/v1/doctor?appointmentId=" + appointmentId)
            .retrieve()
            .bodyToMono(String.class);

        // Асинхронный запрос для получения данных о страховке, связанной с записью
        Mono<String> insuranceResult = webClient.get()
            .uri("http://insurance-service/api/v1/insurance?appointmentId=" + appointmentId)
            .retrieve()
            .bodyToMono(String.class);

        // Объединение результатов трёх запросов
        return Mono.zip(appointmentResult, doctorResult, insuranceResult)
            .map(tuple -> {
                // Создаём карту для объединённых данных
                Map<String, Object> result = new HashMap<>();
                result.put("appointment", tuple.getT1());
                result.put("doctor", tuple.getT2());
                result.put("insurance", tuple.getT3());
                return result;
            });
    }
}
