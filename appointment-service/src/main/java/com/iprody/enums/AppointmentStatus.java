package com.iprody.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AppointmentStatus {
    TIME_BOOKED, BOOKED, PROCESSING, CANCELLED
}
