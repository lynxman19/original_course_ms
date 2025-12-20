package com.iprody.service;

import java.time.ZonedDateTime;

public interface DoctorService {

    boolean reserveSlot(Long doctorId, ZonedDateTime time);
}
