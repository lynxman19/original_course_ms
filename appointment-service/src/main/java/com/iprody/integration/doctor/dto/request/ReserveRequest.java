package com.iprody.integration.doctor.dto.request;

import java.time.ZonedDateTime;

public record ReserveRequest(
        ZonedDateTime time
) {
}
