package com.iprody.service;

import com.iprody.dto.request.AppointmentRequest;
import com.iprody.entity.Appointment;

import java.util.Optional;

public interface AppointmentService {

    Optional<Appointment> createAppointment(AppointmentRequest request);
}
