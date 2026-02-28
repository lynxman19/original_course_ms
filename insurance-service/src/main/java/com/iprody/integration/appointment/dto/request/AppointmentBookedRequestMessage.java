package com.iprody.integration.appointment.dto.request;

import java.util.UUID;

public record AppointmentBookedRequestMessage(
    UUID appointmentId
) {
}
