package com.pesu.expensesubsystem.adapter;

import com.pesu.expensesubsystem.entity.DepartmentBudget;
import com.pesu.expensesubsystem.repository.BudgetRepository;
import com.hrms.db.repositories.Expense_Management.ExpenseBudgetRepositoryImpl;
import java.math.BigDecimal;
import java.util.Optional;

public class BudgetRepositoryAdapter implements BudgetRepository {
    private final ExpenseBudgetRepositoryImpl impl = new ExpenseBudgetRepositoryImpl();

    @Override public DepartmentBudget save(DepartmentBudget b) { return impl.save(b); }
    @Override public Optional<DepartmentBudget> findByDepartment(String d) { return impl.findByDepartment(d); }
    @Override public boolean existsByDepartment(String d) { return impl.existsByDepartment(d); }
    @Override public void updateBudget(String d, BigDecimal a) { impl.updateBudget(d, a); }
}
