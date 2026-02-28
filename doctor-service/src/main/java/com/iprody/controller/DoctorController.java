package com.iprody.controller;

import com.iprody.dto.response.DoctorResponse;
import com.iprody.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService service;

    @GetMapping
    public DoctorResponse getById(@RequestParam String appointmentId) {
        var doctor = service.getDoctorDetailsByAppointmentId(appointmentId);
        return new DoctorResponse(doctor.getName());
    }
}