package com.pesu.expensesubsystem.mock;

import com.pesu.expensesubsystem.entity.DepartmentBudget;
import com.pesu.expensesubsystem.repository.BudgetRepository;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MockBudgetRepository implements BudgetRepository {
    private static final Map<String, DepartmentBudget> database = new ConcurrentHashMap<>();
    
    public MockBudgetRepository() {
        database.put("IT", new DepartmentBudget(1, "IT", new BigDecimal("50000"), new BigDecimal("15000")));
        database.put("HR", new DepartmentBudget(2, "HR", new BigDecimal("30000"), new BigDecimal("5000")));
    }
    
    @Override public Optional<DepartmentBudget> findByDepartment(String name) { return Optional.ofNullable(database.get(name)); }
    @Override public DepartmentBudget save(DepartmentBudget b) { database.put(b.getDepartmentName(), b); return b; }
    @Override public void updateBudget(String name, BigDecimal spent) {}
    @Override public boolean existsByDepartment(String name) { return database.containsKey(name); }
}
