package com.iprody.repository;

import com.iprody.entity.InsuranceConfirmation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

public interface InsuranceConfirmationRepository extends JpaRepository<InsuranceConfirmation, UUID> {

    @Modifying
    @Transactional
    void deleteByAppointmentId(UUID appointmentId);

    Optional<InsuranceConfirmation> findByAppointmentId(UUID appointmentId);
}
