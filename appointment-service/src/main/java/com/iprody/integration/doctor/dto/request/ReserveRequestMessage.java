package com.iprody.integration.doctor.dto.request;

import lombok.Builder;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
public record ReserveRequestMessage(
    UUID appointmentId,
    long doctorId,
    ZonedDateTime time
) implements Serializable {
}