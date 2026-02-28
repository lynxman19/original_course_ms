package com.iprody.integration.appointment.dto.message;

import lombok.Builder;

import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record AppointmentCreationStatusMessage(
    UUID appointmentId,
    AppointmentCreationStatus status,
    Long doctorId,
    String patientName,
    ZonedDateTime appointmentTime
) {
}
