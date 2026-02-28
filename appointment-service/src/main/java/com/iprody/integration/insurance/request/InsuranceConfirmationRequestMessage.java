package com.iprody.integration.insurance.request;

import java.util.UUID;

public record InsuranceConfirmationRequestMessage(
    UUID appointmentId
) {
}
