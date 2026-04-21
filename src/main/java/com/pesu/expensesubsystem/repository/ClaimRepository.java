package com.pesu.expensesubsystem.repository;

import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import java.util.List;
import java.util.Optional;

/**
 * INTERFACE ONLY - Implementation provided by central project with shared DB
 * 
 * Your subsystem does NOT implement this. The main project will provide
 * the implementation connected to the central database.
 */
public interface ClaimRepository {
    ExpenseClaim save(ExpenseClaim claim);
    Optional<ExpenseClaim> findById(Long claimId);
    List<ExpenseClaim> findByEmployeeId(String employeeId);
    List<ExpenseClaim> findByStatus(ClaimStatus status);
    List<ExpenseClaim> findAll();
    void update(ExpenseClaim claim);
    void delete(Long claimId);
    List<ExpenseClaim> findPendingClaimsOlderThan(java.time.LocalDate date);
}