package com.iprody.dto.response;

import lombok.Builder;

@Builder
public record AppointmentResponse(
    Long doctorId,
    String patientName,
    String appointmentTime
) {
}
