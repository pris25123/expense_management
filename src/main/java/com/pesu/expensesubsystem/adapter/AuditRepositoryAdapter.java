package com.pesu.expensesubsystem.adapter;

import com.pesu.expensesubsystem.entity.AuditLog;
import com.pesu.expensesubsystem.enums.ActionType;
import com.pesu.expensesubsystem.repository.AuditRepository;
import com.hrms.db.repositories.Expense_Management.ExpenseAuditRepositoryImpl;
import java.time.LocalDateTime;
import java.util.List;

public class AuditRepositoryAdapter implements AuditRepository {
    private final ExpenseAuditRepositoryImpl impl = new ExpenseAuditRepositoryImpl();

    @Override public AuditLog save(AuditLog log) { return impl.save(log); }
    @Override public List<AuditLog> findByEmployeeId(String id) { return impl.findByEmployeeId(id); }
    @Override public List<AuditLog> findByClaimId(Long id) { return impl.findByClaimId(id); }
    @Override public List<AuditLog> findByAction(ActionType a) { return impl.findByAction(a); }
    @Override public List<AuditLog> findByDateRange(LocalDateTime s, LocalDateTime e) { return impl.findByDateRange(s, e); }
    @Override public List<AuditLog> findAll() { return impl.findAll(); }
}
