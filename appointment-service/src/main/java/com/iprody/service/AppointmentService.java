package com.iprody.service;

import com.iprody.dto.request.AppointmentRequest;
import com.iprody.entity.Appointment;
import com.iprody.enums.AppointmentStatus;

import java.util.Optional;
import java.util.UUID;

/**
 * Интерфейс сервиса для управления записями на прием
 */
public interface AppointmentService {

    /**
     * Создает новую запись на прием на основе переданного запроса
     *
     * @param request объект с данными для создания записи
     * @return Optional с созданной записью, или пустой, если создание не удалось
     */
    Optional<Appointment> createAppointment(AppointmentRequest request);

    /**
     * Изменяет статус записи на прием
     *
     * @param appointmentId уникальный идентификатор записи
     * @param newStatus     новый статус
     */
    void changeAppointmentStatus(UUID appointmentId,
                                 AppointmentStatus newStatus);

    /**
     * Отмена бронирования
     *
     * @param uuid - id бронирования
     */
    void cancelAppointment(UUID uuid);
}