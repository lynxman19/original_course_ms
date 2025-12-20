package com.iprody.repository;

import com.iprody.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.ZonedDateTime;
import java.util.Optional;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    Optional<TimeSlot> findByDoctorIdAndBeginTimeAndReserved(Long doctorId, ZonedDateTime beginTime, boolean reserved);
}
