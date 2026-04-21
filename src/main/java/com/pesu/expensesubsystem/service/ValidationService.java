package com.pesu.expensesubsystem.service;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.CategoryType;
import com.pesu.expensesubsystem.exception.InvalidApproverHierarchyException;
import com.pesu.expensesubsystem.exception.TravelValidationFailedException;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import com.pesu.expensesubsystem.repository.LeaveRepository;
import com.pesu.expensesubsystem.utils.LoggerUtil;

/**
 * Service for all validation logic
 * SOLID: Single Responsibility - Only handles validations
 */
public class ValidationService {
    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    
    public ValidationService(LeaveRepository leaveRepository, EmployeeRepository employeeRepository) {
        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
    }
    
    public void validateTravelClaim(ExpenseClaim claim) {
        if (claim.getCategory() == CategoryType.TRAVEL) {
            boolean hasTravelAuth = leaveRepository.hasTravelAuthorization(
                claim.getEmployeeId(), 
                claim.getExpenseDate()
            );
            
            if (!hasTravelAuth) {
                throw new TravelValidationFailedException(
                    claim.getEmployeeId(), 
                    claim.getExpenseDate().toString()
                );
            }
        }
    }
    
    public void validateApproverHierarchy(String approverId, String employeeId) {
        Employee approver = employeeRepository.getEmployeeOrThrow(approverId);
        Employee employee = employeeRepository.getEmployeeOrThrow(employeeId);
        
        boolean isValidHierarchy = false;
        
        if (approver.isManager()) {
            isValidHierarchy = employee.getManagerId() != null && 
                              employee.getManagerId().equals(approverId);
        } else if (approver.isHR()) {
            isValidHierarchy = true;
        }
        
        if (!isValidHierarchy) {
            throw new InvalidApproverHierarchyException(approverId, employeeId);
        }
    }
    
    public boolean hasApprovalAuthority(String userId, ExpenseClaim claim) {
        Employee user = employeeRepository.getEmployeeOrThrow(userId);
        
        if (user.isHR()) return true;
        if (user.isManager()) {
            Employee claimant = employeeRepository.getEmployeeOrThrow(claim.getEmployeeId());
            return claimant.getManagerId() != null && claimant.getManagerId().equals(userId);
        }
        return false;
    }
}