package com.iprody.integration.appointment.dto.response;

import java.util.UUID;

public record TimeslotReservationResponseMessage(
    UUID appointmentId,
    TimeslotReservationStatus status
) {
}
