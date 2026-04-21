package com.pesu.expensesubsystem;

import com.pesu.expensesubsystem.dto.SubmitClaimRequest;
import com.pesu.expensesubsystem.dto.SubmitClaimResponse;
import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.CategoryType;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.enums.EmployeeRole;
import com.pesu.expensesubsystem.enums.ExceptionCategory;
import com.pesu.expensesubsystem.mock.MockClaimRepository;
import com.pesu.expensesubsystem.mock.MockEmployeeRepository;
import com.pesu.expensesubsystem.patterns.behavioral.ClaimNotifier;
import com.pesu.expensesubsystem.repository.ClaimRepository;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import com.pesu.expensesubsystem.service.BudgetService;
import com.pesu.expensesubsystem.service.ClaimService;
import com.pesu.expensesubsystem.service.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for ClaimService.
 *
 * Tests cover:
 * - Happy path claim submission
 * - Factory pattern usage for different claim categories
 * - Observer pattern notification on claim submission
 * - Exception handling for invalid employees
 * - Repository interactions
 * - Service dependencies (ValidationService, BudgetService)
 *
 * @author Expense Management Team
 * @version 1.0
 */
@DisplayName("ClaimService Unit Tests")
public class ClaimServiceTest {

    // Service under test
    private ClaimService claimService;

    // Mock dependencies
    @Mock private ClaimRepository claimRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private ValidationService validationService;
    @Mock private BudgetService budgetService;
    @Mock private ClaimNotifier claimNotifier;

    // Test data
    private Employee testEmployee;
    private ExpenseClaim testClaim;
    private SubmitClaimRequest validRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Initialize service with mocked dependencies
        claimService = new ClaimService(
            claimRepository,
            employeeRepository,
            validationService,
            budgetService,
            claimNotifier
        );

        // Setup test data
        setupTestData();
        setupMockBehavior();
    }

    private void setupTestData() {
        // Create test employee
        testEmployee = new Employee();
        testEmployee.setEmployeeId("EMP001");
        testEmployee.setName("John Doe");
        testEmployee.setDepartment("IT");
        testEmployee.setRole(EmployeeRole.EMPLOYEE);
        testEmployee.setManagerId("MGR001");

        // Create test claim
        testClaim = new ExpenseClaim();
        testClaim.setClaimId(1L);
        testClaim.setEmployeeId("EMP001");
        testClaim.setAmount(new BigDecimal("1000.00"));
        testClaim.setCategory(CategoryType.TRAVEL);
        testClaim.setDescription("Conference travel");
        testClaim.setStatus(ClaimStatus.PENDING);

        // Create valid request
        validRequest = new SubmitClaimRequest();
        validRequest.setEmployeeId("EMP001");
        validRequest.setAmount(new BigDecimal("1000.00"));
        validRequest.setCategory(CategoryType.TRAVEL);
        validRequest.setDescription("Conference travel");
        validRequest.setExpenseDate(LocalDate.now());
    }

    private void setupMockBehavior() {
        // Mock employee repository
        when(employeeRepository.getEmployeeOrThrow("EMP001")).thenReturn(testEmployee);
        when(employeeRepository.getEmployeeOrThrow("INVALID")).thenThrow(
            new InvalidEmployeeIdException("Employee not found", "EMP_NOT_FOUND", ExceptionCategory.MAJOR)
        );

        // Mock claim repository
        when(claimRepository.save(any(ExpenseClaim.class))).thenReturn(testClaim);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(testClaim));
        when(claimRepository.findById(999L)).thenReturn(Optional.empty());
        when(claimRepository.findByEmployeeId("EMP001")).thenReturn(Arrays.asList(testClaim));

        // Mock other services - do nothing by default (happy path)
        doNothing().when(validationService).validateTravelClaim(any(ExpenseClaim.class));
        doNothing().when(budgetService).checkBudget(any(ExpenseClaim.class));
        doNothing().when(claimNotifier).notifyClaimSubmitted(any(ExpenseClaim.class));
    }

    // ===== HAPPY PATH TESTS =====

    @Test
    @DisplayName("Should successfully submit valid travel claim")
    void shouldSubmitValidTravelClaim() {
        // When
        SubmitClaimResponse response = claimService.submitClaim(validRequest);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("Claim submitted successfully", response.getMessage());
        assertEquals(ClaimStatus.PENDING, response.getStatus());
        assertNotNull(response.getClaimId());

        // Verify interactions
        verify(employeeRepository).getEmployeeOrThrow("EMP001");
        verify(claimRepository).save(any(ExpenseClaim.class));
        verify(validationService).validateTravelClaim(any(ExpenseClaim.class));
        verify(budgetService).checkBudget(any(ExpenseClaim.class));
        verify(claimNotifier).notifyClaimSubmitted(any(ExpenseClaim.class));
    }

    @Test
    @DisplayName("Should create different claim types using Factory pattern")
    void shouldCreateDifferentClaimTypesUsingFactory() {
        // Test TRAVEL claim
        validRequest.setCategory(CategoryType.TRAVEL);
        claimService.submitClaim(validRequest);
        verify(claimRepository).save(argThat(claim ->
            claim.getCategory() == CategoryType.TRAVEL));

        // Test FOOD claim
        validRequest.setCategory(CategoryType.FOOD);
        claimService.submitClaim(validRequest);
        verify(claimRepository, times(2)).save(any(ExpenseClaim.class));
    }

    @Test
    @DisplayName("Should retrieve claim by ID")
    void shouldRetrieveClaimById() {
        // When
        ExpenseClaim result = claimService.getClaim(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getClaimId());
        assertEquals("EMP001", result.getEmployeeId());
        verify(claimRepository).findById(1L);
    }

    @Test
    @DisplayName("Should retrieve employee's claims")
    void shouldRetrieveEmployeeClaims() {
        // When
        List<ExpenseClaim> claims = claimService.getEmployeeClaims("EMP001");

        // Then
        assertNotNull(claims);
        assertEquals(1, claims.size());
        assertEquals("EMP001", claims.get(0).getEmployeeId());
        verify(employeeRepository).getEmployeeOrThrow("EMP001");
        verify(claimRepository).findByEmployeeId("EMP001");
    }

    // ===== EXCEPTION HANDLING TESTS =====

    @Test
    @DisplayName("Should throw exception for invalid employee ID")
    void shouldThrowExceptionForInvalidEmployeeId() {
        // Given
        SubmitClaimRequest invalidRequest = new SubmitClaimRequest();
        invalidRequest.setEmployeeId("INVALID");
        invalidRequest.setAmount(new BigDecimal("1000.00"));
        invalidRequest.setCategory(CategoryType.TRAVEL);

        // When & Then
        InvalidEmployeeIdException exception = assertThrows(
            InvalidEmployeeIdException.class,
            () -> claimService.submitClaim(invalidRequest)
        );

        assertEquals("EMP_NOT_FOUND", exception.getErrorCode());
        verify(employeeRepository).getEmployeeOrThrow("INVALID");
        verify(claimRepository, never()).save(any(ExpenseClaim.class));
    }

    @Test
    @DisplayName("Should throw exception when claim not found")
    void shouldThrowExceptionWhenClaimNotFound() {
        // When & Then
        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> claimService.getClaim(999L)
        );

        assertTrue(exception.getMessage().contains("Claim not found"));
        verify(claimRepository).findById(999L);
    }

    // ===== VALIDATION SERVICE INTEGRATION TESTS =====

    @Test
    @DisplayName("Should call validation service during claim submission")
    void shouldCallValidationServiceDuringSubmission() {
        // When
        claimService.submitClaim(validRequest);

        // Then
        verify(validationService).validateTravelClaim(any(ExpenseClaim.class));
    }

    @Test
    @DisplayName("Should propagate validation service exceptions")
    void shouldPropagateValidationServiceExceptions() {
        // Given
        doThrow(new RuntimeException("Validation failed"))
            .when(validationService).validateTravelClaim(any(ExpenseClaim.class));

        // When & Then
        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> claimService.submitClaim(validRequest)
        );

        assertTrue(exception.getMessage().contains("Validation failed"));
    }

    // ===== BUDGET SERVICE INTEGRATION TESTS =====

    @Test
    @DisplayName("Should call budget service during claim submission")
    void shouldCallBudgetServiceDuringSubmission() {
        // When
        claimService.submitClaim(validRequest);

        // Then
        verify(budgetService).checkBudget(any(ExpenseClaim.class));
    }

    @Test
    @DisplayName("Should propagate budget service exceptions")
    void shouldPropagateBudgetServiceExceptions() {
        // Given
        doThrow(new RuntimeException("Budget exceeded"))
            .when(budgetService).checkBudget(any(ExpenseClaim.class));

        // When & Then
        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> claimService.submitClaim(validRequest)
        );

        assertTrue(exception.getMessage().contains("Budget exceeded"));
    }

    // ===== OBSERVER PATTERN TESTS =====

    @Test
    @DisplayName("Should notify observers when claim is submitted")
    void shouldNotifyObserversWhenClaimSubmitted() {
        // When
        claimService.submitClaim(validRequest);

        // Then
        verify(claimNotifier).notifyClaimSubmitted(any(ExpenseClaim.class));
    }

    @Test
    @DisplayName("Should continue processing even if notification fails")
    void shouldContinueProcessingEvenIfNotificationFails() {
        // Given
        doThrow(new RuntimeException("Notification failed"))
            .when(claimNotifier).notifyClaimSubmitted(any(ExpenseClaim.class));

        // When & Then - should not throw exception
        assertDoesNotThrow(() -> claimService.submitClaim(validRequest));

        // But notification should have been attempted
        verify(claimNotifier).notifyClaimSubmitted(any(ExpenseClaim.class));
    }

    // ===== BOUNDARY TESTS =====

    @Test
    @DisplayName("Should handle zero amount claims")
    void shouldHandleZeroAmountClaims() {
        // Given
        validRequest.setAmount(BigDecimal.ZERO);

        // When & Then - should not throw exception (validation happens elsewhere)
        assertDoesNotThrow(() -> claimService.submitClaim(validRequest));
    }

    @Test
    @DisplayName("Should handle large amount claims")
    void shouldHandleLargeAmountClaims() {
        // Given
        validRequest.setAmount(new BigDecimal("999999.99"));

        // When & Then
        assertDoesNotThrow(() -> claimService.submitClaim(validRequest));
    }

    @Test
    @DisplayName("Should handle empty employee claims list")
    void shouldHandleEmptyEmployeeClaimsList() {
        // Given
        when(claimRepository.findByEmployeeId("EMP001")).thenReturn(Arrays.asList());

        // When
        List<ExpenseClaim> claims = claimService.getEmployeeClaims("EMP001");

        // Then
        assertNotNull(claims);
        assertTrue(claims.isEmpty());
    }

    // ===== FACTORY PATTERN VERIFICATION =====

    @Test
    @DisplayName("Should use correct factory for each category")
    void shouldUseCorrectFactoryForEachCategory() {
        // Test all categories
        CategoryType[] categories = {
            CategoryType.TRAVEL,
            CategoryType.FOOD,
            CategoryType.ACCOMMODATION,
            CategoryType.OTHER
        };

        for (CategoryType category : categories) {
            validRequest.setCategory(category);
            claimService.submitClaim(validRequest);

            // Verify that save was called (factory created claim successfully)
            verify(claimRepository, atLeastOnce()).save(
                argThat(claim -> claim.getCategory() == category)
            );
        }
    }
}