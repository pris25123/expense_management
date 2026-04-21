package com.pesu.expensesubsystem.adapter;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import com.hrms.db.repositories.Expense_Management.ExpenseEmployeeRepositoryImpl;
import java.util.List;
import java.util.Optional;

public class EmployeeRepositoryAdapter implements EmployeeRepository {
    private final ExpenseEmployeeRepositoryImpl impl = new ExpenseEmployeeRepositoryImpl();

    @Override public Employee save(Employee e) { return impl.save(e); }
    @Override public Optional<Employee> findById(String id) { return impl.findById(id); }
    @Override public Employee getEmployeeOrThrow(String id) { return impl.getEmployeeOrThrow(id); }
    @Override public boolean existsById(String id) { return impl.existsById(id); }
    @Override public List<Employee> findByDepartment(String d) { return impl.findByDepartment(d); }
    @Override public List<Employee> findByManagerId(String m) { return impl.findByManagerId(m); }
    @Override public List<Employee> findAll() { return impl.findAll(); }
}
