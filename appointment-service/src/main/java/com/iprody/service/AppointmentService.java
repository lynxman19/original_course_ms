package com.iprody.service;

import com.iprody.dto.request.AppointmentRequest;
import com.iprody.entity.Appointment;

public interface AppointmentService {

    Appointment createAppointment(AppointmentRequest request);
}
