package com.iprody.service;

import com.iprody.dto.request.AppointmentRequest;
import com.iprody.entity.Appointment;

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
     * Изменяет статус записи на прием (забронирована или освобождена)
     *
     * @param appointmentId уникальный идентификатор записи
     * @param reserved      статус: true - зарезервирована, false - освобождена
     */
    void changeAppointmentStatus(UUID appointmentId,
                                 boolean reserved);
}