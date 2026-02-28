package com.iprody.integration.insurance.dto.response;

import java.util.UUID;

public record InsuranceConfirmationCreatedResponseMessage(

    UUID appointmentId,
    UUID insuranceConfirmationId

) {
}
