package com.iprody.integration.appointment.dto.request;

import java.time.ZonedDateTime;
import java.util.UUID;

public record TimeslotReservationRequestMessage (
    UUID appointmentId,
    Long doctorId,
    String patientName,
    ZonedDateTime appointmentTime
) {
}
