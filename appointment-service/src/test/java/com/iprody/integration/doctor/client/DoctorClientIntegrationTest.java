package com.iprody.integration.doctor.client;

import com.iprody.integration.doctor.dto.request.ReserveRequest;
import com.iprody.integration.doctor.dto.response.ReserveResponse;
import feign.FeignException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import java.time.ZonedDateTime;

import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;

@SpringBootTest
@ActiveProfiles("test")
@EnableWireMock( // Включает и настраивает WireMock сервер для мокирования внешних HTTP-запросов
        @ConfigureWireMock(
                name = "doctor-service", // Название мок-сервиса
                port = 9999, // Порт, на котором работает WireMock
                baseUrlProperties = "http://localhost", // Базовый URL для клиента
                filesUnderClasspath = "wiremock" // Папка с файлами сценариев мок-ответов
        )
)
public class DoctorClientIntegrationTest {

    @Autowired
    private DoctorClient doctorClient;

    @Test
    void testReserveTime_Success() {
        ReserveRequest request = new ReserveRequest(ZonedDateTime.now());

        ReserveResponse result = doctorClient.reserveTime(1L, request);

        Assertions.assertTrue(result.reserved());
        verify(postRequestedFor(urlEqualTo("/api/v1/doctors/1/reserve")));
    }

    @Test
    void testReserveTime_Conflict() {
        ReserveRequest request = new ReserveRequest(ZonedDateTime.now());

        ReserveResponse result = doctorClient.reserveTime(409L, request);

        Assertions.assertFalse(result.reserved());
        verify(postRequestedFor(urlEqualTo("/api/v1/doctors/409/reserve")));
    }

    @Test
    void testReserveTime_NotFound() {
        ReserveRequest request = new ReserveRequest(ZonedDateTime.now());

        Assertions.assertThrows(FeignException.NotFound.class, () -> {
            doctorClient.reserveTime(404L, request);
        });
    }

    @Test
    void testReserveTime_ServerError() {
        ReserveRequest request = new ReserveRequest(ZonedDateTime.now());

        Assertions.assertThrows(FeignException.InternalServerError.class, () -> {
            doctorClient.reserveTime(500L, request);
        });
    }

    @Test
    void testReserveTime_BadRequest() {
        ReserveRequest request = new ReserveRequest(ZonedDateTime.now());

        Assertions.assertThrows(FeignException.BadRequest.class, () -> {
            doctorClient.reserveTime(400L, request);
        });
    }
}