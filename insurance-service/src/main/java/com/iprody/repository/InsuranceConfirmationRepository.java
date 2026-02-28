package com.iprody.repository;

import com.iprody.entity.InsuranceConfirmation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InsuranceConfirmationRepository extends JpaRepository<InsuranceConfirmation, UUID> {
}
