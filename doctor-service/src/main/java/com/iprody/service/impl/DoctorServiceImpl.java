package com.iprody.service.impl;

import com.iprody.entity.TimeSlot;
import com.iprody.repository.TimeSlotRepository;
import com.iprody.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final TimeSlotRepository timeSlotRepository;

    @Transactional
    @Override
    public boolean reserveSlot(Long doctorId, ZonedDateTime time) {
        Optional<TimeSlot> optionalTimeSlot = timeSlotRepository.findByDoctorIdAndBeginTimeAndReserved(doctorId, time, false);

        if (optionalTimeSlot.isPresent()) {
            TimeSlot timeSlot = optionalTimeSlot.get();
            timeSlot.setReserved(true);
            timeSlotRepository.save(timeSlot);
            return true;
        } else {
            return false;
        }
    }
}