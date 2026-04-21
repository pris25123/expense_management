package com.pesu.expensesubsystem.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Employee entity - Data comes from Central DB
 */
public class Employee {
    private String employeeId;
    private String name;
    private String email;
    private String department;
    private String role;
    private String managerId;
    private List<ExpenseClaim> claims;
    
    public Employee(String employeeId, String name, String email, 
                   String department, String role, String managerId) {
        this.employeeId = employeeId;
        this.name = name;
        this.email = email;
        this.department = department;
        this.role = role;
        this.managerId = managerId;
        this.claims = new ArrayList<>();
    }
    
    // Getters
    public String getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getRole() { return role; }
    public String getManagerId() { return managerId; }
    public List<ExpenseClaim> getClaims() { return claims; }
    
    public void addClaim(ExpenseClaim claim) { this.claims.add(claim); }
    
    public boolean isManager() {
        return "MANAGER".equalsIgnoreCase(role) || "HR".equalsIgnoreCase(role);
    }
    
    public boolean isHR() {
        return "HR".equalsIgnoreCase(role);
    }
}