package com.iprody.controller;

import com.iprody.controller.docs.AppointmentControllerDocs;
import com.iprody.dto.request.AppointmentRequest;
import com.iprody.dto.response.AppointmentResponse;
import com.iprody.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appointments")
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
}