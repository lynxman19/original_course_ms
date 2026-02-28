package com.iprody.integration.appointment.dto.response;

import lombok.Builder;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record ReserveResponseMessage(
    boolean reserved,
    UUID appointmentId,
    Long doctorId,
    ZonedDateTime time
) implements Serializable {
}
