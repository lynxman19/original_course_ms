package com.iprody.dto.response;

import lombok.Builder;

@Builder
public record AppointmentResponse(
        boolean reserved,
        Long doctorId,
        String patientName,
        String appointmentTime
) {
}
