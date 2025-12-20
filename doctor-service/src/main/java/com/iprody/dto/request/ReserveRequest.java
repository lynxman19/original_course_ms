package com.iprody.dto.request;

import java.time.ZonedDateTime;

public record ReserveRequest(
        ZonedDateTime time
) {
}
