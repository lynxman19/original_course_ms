package com.iprody.service.impl;

import com.iprody.dto.request.AppointmentRequest;
import com.iprody.entity.Appointment;
import com.iprody.enums.AppointmentStatus;
import com.iprody.repository.AppointmentRepository;
import com.iprody.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository repository;

    @Transactional
    public Appointment createAppointment(AppointmentRequest request) {
        boolean reserved = true; // TODO: подключить клиент

        if (reserved) {
            Appointment appointment = Appointment.builder()
                    .doctorId(request.doctorId())
                    .patientName(request.patientName())
                    .appointmentTime(request.appointmentTime())
                    .status(AppointmentStatus.BOOKED)
                    .build();

            return repository.save(appointment);
        } else {
            throw new RuntimeException("Не удалось забронировать время");
        }
    }
}
