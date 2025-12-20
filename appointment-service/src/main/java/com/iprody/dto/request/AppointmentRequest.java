package com.iprody.dto.request;

import java.time.ZonedDateTime;

public record AppointmentRequest(
    Long doctorId,
    String patientName,
    ZonedDateTime appointmentTime
) {}
