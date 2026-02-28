package com.iprody.controller;

import com.iprody.controller.docs.AppointmentControllerDocs;
import com.iprody.dto.request.AppointmentRequest;
import com.iprody.dto.response.AppointmentResponse;
import com.iprody.entity.Appointment;
import com.iprody.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appointment")
@RequiredArgsConstructor
public class AppointmentController implements AppointmentControllerDocs {

    private final AppointmentService service;

    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@RequestBody AppointmentRequest request) {
        service.createAppointment(request);

        var response = AppointmentResponse.builder()
            .doctorId(request.doctorId())
            .appointmentTime(request.appointmentTime().toString())
            .patientName(request.patientName())
            .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{appointmentId}")
    public AppointmentResponse getById(@PathVariable String appointmentId) {
        Appointment appointment = service.getById(appointmentId).orElseThrow();

        return AppointmentResponse.builder()
            .doctorId(appointment.getDoctorId())
            .appointmentTime(appointment.getAppointmentTime().toString())
            .patientName(appointment.getPatientName())
            .build();
    }
}