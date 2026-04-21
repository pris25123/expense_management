package com.pesu.expensesubsystem.mock;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.exception.InvalidEmployeeIdException;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MockEmployeeRepository implements EmployeeRepository {
    private static final Map<String, Employee> database = new ConcurrentHashMap<>();
    
    public MockEmployeeRepository() {
        database.put("EMP001", new Employee("EMP001", "John Doe", "john@company.com", "IT", "EMPLOYEE", "MGR001"));
        database.put("MGR001", new Employee("MGR001", "Alice Manager", "alice@company.com", "IT", "MANAGER", "HR001"));
        database.put("HR001", new Employee("HR001", "Carol HR", "carol@company.com", "HR", "HR", null));
    }
    
    @Override public Optional<Employee> findById(String id) { return Optional.ofNullable(database.get(id)); }
    @Override public Employee getEmployeeOrThrow(String id) {
        Employee emp = database.get(id);
        if (emp == null) throw new InvalidEmployeeIdException(id);
        return emp;
    }
    @Override public boolean existsById(String id) { return database.containsKey(id); }
    @Override public Employee save(Employee e) { database.put(e.getEmployeeId(), e); return e; }
    @Override public List<Employee> findAll() { return new ArrayList<>(database.values()); }
    @Override public List<Employee> findByDepartment(String dept) { return new ArrayList<>(); }
    @Override public List<Employee> findByManagerId(String mid) { return new ArrayList<>(); }
}
