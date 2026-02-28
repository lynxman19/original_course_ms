package com.iprody.repository;

import com.iprody.entity.TimeSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TimeSlot> findByDoctorIdAndBeginTimeAndReserved(Long doctorId,
                                                             ZonedDateTime beginTime,
                                                             boolean reserved);

    @Modifying
    @Transactional
    void deleteByAppointmentId(UUID appointmentId);

    Optional<TimeSlot> findByAppointmentId(UUID appointmentId);
}
