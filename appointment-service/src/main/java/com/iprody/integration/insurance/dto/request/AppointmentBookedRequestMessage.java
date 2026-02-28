package com.iprody.integration.insurance.dto.request;

import java.util.UUID;

public record AppointmentBookedRequestMessage(
    UUID appointmentId
) {
}
