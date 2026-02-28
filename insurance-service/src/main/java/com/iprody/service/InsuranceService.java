package com.iprody.service;

import com.iprody.entity.InsuranceConfirmation;

import java.util.UUID;

/**
 * Сервис для работы с страховыми подтверждениями.
 */
public interface InsuranceService {

    /**
     * Создает страховое подтверждение на основе идентификатора бронирования.
     *
     * @param appointmentId идентификатор бронирования
     * @return созданное страховое подтверждение
     */
    InsuranceConfirmation createConfirmation(UUID appointmentId);

    /**
     * Удаление страхового подтверждения по id записи
     *
     * @param appointmentId id записи
     */
    void deleteConfirmationByAppointmentId(UUID appointmentId);

    InsuranceConfirmation getInsuranceDetailsByAppointmentId(String appointmentId);
}