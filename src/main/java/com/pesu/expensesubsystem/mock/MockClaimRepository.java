package com.pesu.expensesubsystem.mock;

import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.repository.ClaimRepository;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class MockClaimRepository implements ClaimRepository {
    private static final Map<Long, ExpenseClaim> database = new ConcurrentHashMap<>();
    private static Long currentId = 1L;
    
    @Override
    public ExpenseClaim save(ExpenseClaim claim) {
        if (claim.getClaimId() == null) claim.setClaimId(currentId++);
        database.put(claim.getClaimId(), claim);
        return claim;
    }
    
    @Override
    public Optional<ExpenseClaim> findById(Long claimId) {
        return Optional.ofNullable(database.get(claimId));
    }
    
    @Override
    public List<ExpenseClaim> findByEmployeeId(String employeeId) {
        return database.values().stream()
                .filter(c -> c.getEmployeeId().equals(employeeId))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ExpenseClaim> findByStatus(ClaimStatus status) {
        return database.values().stream()
                .filter(c -> c.getStatus() == status)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ExpenseClaim> findAll() {
        return new ArrayList<>(database.values());
    }
    
    @Override
    public void update(ExpenseClaim claim) {
        database.put(claim.getClaimId(), claim);
    }
    
    @Override
    public void delete(Long claimId) {
        database.remove(claimId);
    }
    
    @Override
    public List<ExpenseClaim> findPendingClaimsOlderThan(LocalDate date) {
        return database.values().stream()
                .filter(c -> c.getStatus() == ClaimStatus.PENDING)
                .filter(c -> c.getSubmissionDate().isBefore(date))
                .collect(Collectors.toList());
    }
}
