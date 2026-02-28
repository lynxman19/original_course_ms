package com.iprody.integration.appointment.dto.response;

import java.util.UUID;

public record InsuranceConfirmationCreatedResponseMessage(

    UUID appointmentId,
    UUID insuranceConfirmationId

) {
}
