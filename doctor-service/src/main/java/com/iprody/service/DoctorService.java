package com.iprody.service;

import com.iprody.entity.Doctor;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Интерфейс сервиса для управления бронированиями и резервированием у врача.
 */
public interface DoctorService {

    /**
     * Резервирует временной слот у врача для конкретной записи на прием.
     *
     * @param appointmentId ID записи на прием, для которой бронируется слот
     * @param doctorId      ID врача, у которого производится резервирование
     * @param time          Время, на которое резервируется слот
     */
    void reserveSlot(UUID appointmentId,
                     Long doctorId,
                     ZonedDateTime time);

    /**
     * Удаляет резервирование по идентификатору записи на прием.
     *
     * @param appointmentId ID записи на прием, резервирование которой нужно удалить
     */
    void deleteReservationByAppointmentId(UUID appointmentId);

    Doctor getDoctorDetailsByAppointmentId(String appointmentId);
}