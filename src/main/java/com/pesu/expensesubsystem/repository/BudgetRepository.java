package com.pesu.expensesubsystem.repository;

import com.pesu.expensesubsystem.entity.DepartmentBudget;
import java.util.Optional;

/**
 * INTERFACE ONLY - Implementation provided by central project with shared DB
 */
public interface BudgetRepository {
    Optional<DepartmentBudget> findByDepartment(String departmentName);
    DepartmentBudget save(DepartmentBudget budget);
    void updateBudget(String departmentName, java.math.BigDecimal newSpent);
    boolean existsByDepartment(String departmentName);
}