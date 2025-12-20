package com.iprody.integration.doctor.dto.response;

import lombok.Builder;

import java.time.ZonedDateTime;

@Builder
public record ReserveResponse (
        boolean reserved,
        Long doctorId,
        ZonedDateTime time
) {
}
