package com.iprody.integration.doctor.request;

import lombok.Builder;

import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record TimeslotReservationRequestMessage(
    UUID appointmentId,
    Long doctorId,
    String patientName,
    ZonedDateTime appointmentTime
) {
}
