package com.iprody.integration.appointment.dto.request;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.UUID;

public record ReserveRequestMessage(
    UUID appointmentId,
    long doctorId,
    ZonedDateTime time
) implements Serializable {
}