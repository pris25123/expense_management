package com.pesu.expensesubsystem.adapter;

import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.repository.ClaimRepository;
import com.hrms.db.repositories.Expense_Management.ExpenseClaimRepositoryImpl;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ClaimRepositoryAdapter implements ClaimRepository {
    private final ExpenseClaimRepositoryImpl impl = new ExpenseClaimRepositoryImpl();
    
    @Override
    public ExpenseClaim save(ExpenseClaim claim) { return impl.save(claim); }
    
    @Override
    public Optional<ExpenseClaim> findById(Long id) { return impl.findById(id); }
    
    @Override
    public List<ExpenseClaim> findByEmployeeId(String empId) { return impl.findByEmployeeId(empId); }
    
    @Override
    public List<ExpenseClaim> findByStatus(ClaimStatus status) { return impl.findByStatus(status); }
    
    @Override
    public List<ExpenseClaim> findAll() { return impl.findAll(); }
    
    @Override
    public void update(ExpenseClaim claim) { impl.update(claim); }
    
    @Override
    public void delete(Long id) { impl.delete(id); }
    
    @Override
    public List<ExpenseClaim> findPendingClaimsOlderThan(LocalDate date) { return impl.findPendingClaimsOlderThan(date); }
}
