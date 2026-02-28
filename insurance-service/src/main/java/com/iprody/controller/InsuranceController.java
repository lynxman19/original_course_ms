package com.iprody.controller;

import com.iprody.dto.response.InsuranceResponse;
import com.iprody.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/insurance")
@RequiredArgsConstructor
public class InsuranceController {

    private final InsuranceService service;

    @GetMapping
    public InsuranceResponse getById(@RequestParam String appointmentId) {
        var insurance = service.getInsuranceDetailsByAppointmentId(appointmentId);
        return new InsuranceResponse(insurance.getInsuranceAmount());
    }
}