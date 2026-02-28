package com.iprody.integration.appointment.dto.response;

import java.util.UUID;

public record InsuranceConfirmationResponseMessage(
    UUID appointmentId,
    InsuranceConfirmationStatus status
) {
}
