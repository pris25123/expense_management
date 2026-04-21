# Expense Management Subsystem - Complete Study Guide

## 🎯 Course: Object Oriented Analysis and Design (UE23CS352B)
## 📋 Assessment: Comprehensive Implementation Review

---

## 📖 Table of Contents

1. [System Overview](#system-overview)
2. [Architecture & Design Patterns](#architecture--design-patterns)
3. [GRASP Principles Implementation](#grasp-principles-implementation)
4. [SOLID Principles Compliance](#solid-principles-compliance)
5. [Design Patterns Used](#design-patterns-used)
6. [Data Models & Entities](#data-models--entities)
7. [Service Layer Architecture](#service-layer-architecture)
8. [Exception Handling Framework](#exception-handling-framework)
9. [Integration Points](#integration-points)
10. [Testing Strategy](#testing-strategy)
11. [Code Quality & Documentation](#code-quality--documentation)
12. [Setup & Configuration](#setup--configuration)
13. [Usage Examples](#usage-examples)

---

## 🏗️ System Overview

The **Expense Management Subsystem** is a comprehensive solution for handling employee expense claims within an enterprise HRMS (Human Resource Management System). It provides end-to-end functionality from claim submission to payroll integration.

### Core Functionalities

- **Employee Portal**: Submit expense claims with receipt uploads
- **Manager Portal**: Approve/reject claims with budget validation
- **HR Portal**: Monitor system health, reassign timed-out claims
- **Audit Trail**: Complete logging of all system activities
- **Payroll Integration**: Automatic data transfer for approved claims
- **Budget Management**: Department-level budget tracking and enforcement

### Key Features

- ✅ Multi-role access control (Employee, Manager, HR)
- ✅ Category-based claim processing (Travel, Food, Accommodation, Other)
- ✅ Hierarchical approval workflows
- ✅ Budget validation and tracking
- ✅ Receipt document management
- ✅ Comprehensive audit logging
- ✅ Exception handling with error codes
- ✅ Notification system
- ✅ Integration with Leave Management and Payroll systems

---

## 🏛️ Architecture & Design Patterns

### Layered Architecture Pattern

```
┌─────────────────────────────────────────────────────────┐
│                    UI Layer (Swing)                      │
│  ┌──────────┬──────────┬──────────┬──────────┬──────────┐
│  │Dashboard │Submit    │MyClaims  │Approval  │Budget    │
│  │          │Claim     │          │          │          │
│  └──────────┴──────────┴──────────┴──────────┴──────────┘
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────┴──────────────────────────────────┐
│         ExpenseSubsystemFacade (Entry Point)            │
│                                                         │
│  Methods organized by user roles:                       │
│  • Employee: submitClaim(), viewMyClaims()              │
│  • Manager: viewPendingClaims(), processApproval()      │
│  • HR: getTimedOutClaims(), reassignTimedOutClaim()     │
│  • Integration: getApprovedClaimsForPayroll()           │
└────┬────────────────────────────────────────────┬───────┘
     │                                            │
┌────┴────────────────────────────┐  ┌──────────┴───────┐
│      Service Layer (6 Services)  │  │ Adapter Pattern  │
├────────────────────────────────┤  ├──────────────────┤
│ • ClaimService                 │  │ Repository       │
│ • ApprovalService              │  │ Adapters (6)     │
│ • BudgetService                │  │   ↓              │
│ • ValidationService            │  │ HRMS Database    │
│ • AuditService                 │  │   Jar            │
│ • NotificationService          │  │                  │
└────┬────────────────────────────┘  └──────────────────┘
     │
┌────┴────────────────────────────────────────────────────┐
│         Repository Interfaces (6)                       │
│ • ClaimRepository               • BudgetRepository      │
│ • EmployeeRepository            • AuditRepository       │
│ • LeaveRepository               • ReceiptRepository     │
└────┬────────────────────────────────┬──────────────────┘
     │                                │
┌────┴──────────────────┐  ┌─────────┴────────────────────┐
│  Mock Implementations  │  │ Real Implementations         │
│  (In-Memory for UI)    │  │ (Connect to Central DB)      │
└───────────────────────┘  └──────────────────────────────┘
```

### Design Patterns Implemented

| Pattern Type | Pattern Name | Implementation | Purpose |
|-------------|-------------|----------------|---------|
| **Creational** | Factory Method | `ClaimFactory` + 4 concrete factories | Create category-specific expense claims |
| **Behavioral** | Strategy | `ApprovalStrategy` + 3 implementations | Handle different approval workflows |
| **Behavioral** | Observer | `ClaimObserver` + 2 implementations | Notify stakeholders of claim events |
| **Structural** | Adapter | `PayrollSystemAdapter` + Repository Adapters | Bridge external APIs to internal interfaces |
| **Structural** | Facade | `ExpenseSubsystemFacade` | Unified entry point for all subsystem operations |

---

## 🎯 GRASP Principles Implementation

GRASP (General Responsibility Assignment Software Patterns) principles guide object design and responsibility assignment.

### 1. **Creator Pattern**
- **Implementation**: `ExpenseSubsystemFacade` creates and manages service instances
- **Code Location**: Constructor of `ExpenseSubsystemFacade.java`
- **Rationale**: Facade creates services it coordinates, establishing the "who creates what" relationship

### 2. **Information Expert**
- **Implementation**: Each service owns its domain logic
  - `ValidationService` - All validation logic
  - `BudgetService` - All budget operations
  - `AuditService` - All audit logging
- **Benefit**: Encapsulates domain knowledge where it's most relevant

### 3. **Low Coupling**
- **Implementation**: Repository interfaces decouple data access from business logic
- **Code**: Services depend on interfaces, not concrete implementations
- **Benefit**: Changes in data layer don't affect business logic

### 4. **High Cohesion**
- **Implementation**: Services focused on single responsibilities
- **Example**: `NotificationService` only handles notifications, nothing else
- **Benefit**: Easier maintenance and testing

### 5. **Controller**
- **Implementation**: `ExpenseSubsystemFacade` acts as controller for subsystem operations
- **Pattern**: Methods organized by user roles (Employee, Manager, HR, Integration)
- **Benefit**: Centralizes system operations and access control

### 6. **Polymorphism**
- **Implementation**: Strategy pattern for approval logic
- **Code**: `ApprovalStrategy` interface with multiple implementations
- **Benefit**: Different approval rules can be applied based on claim characteristics

### 7. **Pure Fabrication**
- **Implementation**: `ValidationService` and `NotificationService`
- **Rationale**: Created for convenience and high cohesion, not representing real domain concepts
- **Benefit**: Improves design without adding domain complexity

### 8. **Indirection**
- **Implementation**: Adapter pattern for external system integration
- **Example**: `PayrollSystemAdapter` provides indirection between internal interface and external API
- **Benefit**: Reduces coupling between subsystems

### 9. **Protected Variations**
- **Implementation**: Strategy pattern protects against variations in approval rules
- **Code**: New approval strategies can be added without modifying existing code
- **Benefit**: Isolates changes to specific strategy implementations

---

## 🔧 SOLID Principles Compliance

SOLID principles ensure maintainable and extensible object-oriented design.

### 1. **Single Responsibility Principle (SRP)**
✅ **COMPLIANT**
- Each service class has ONE reason to change:
  - `ClaimService`: Only handles claim submission and retrieval
  - `ApprovalService`: Only manages approval workflow
  - `BudgetService`: Only handles budget validation and updates
  - `ValidationService`: Only performs validations
  - `AuditService`: Only logs audit events
  - `NotificationService`: Only sends notifications

⚠️ **VIOLATION IDENTIFIED**
- `ExpenseSubsystemFacade`: Has too many responsibilities (60+ methods)
- **Recommended Fix**: Split into role-specific facades (EmployeeFacade, ManagerFacade, HRFacade)

### 2. **Open/Closed Principle (OCP)**
✅ **COMPLIANT**
- Strategy pattern allows extension without modification:
  ```java
  // New approval strategies can be added without changing existing code
  if (claim.getAmount() >= 10000) {
      strategyContext.setStrategy(new HighValueApprovalStrategy());
  } else if (claim.getCategory() == TRAVEL) {
      strategyContext.setStrategy(new TravelApprovalStrategy());
  } else {
      strategyContext.setStrategy(new NormalApprovalStrategy());
  }
  ```
- Observer pattern allows new observer types without modifying subject
- Factory pattern enables new claim types without changing factory logic

### 3. **Liskov Substitution Principle (LSP)**
✅ **COMPLIANT**
- All `ApprovalStrategy` implementations are interchangeable:
  - `NormalApprovalStrategy`
  - `HighValueApprovalStrategy`
  - `TravelApprovalStrategy`
- All can be substituted wherever `ApprovalStrategy` is expected
- Contract is maintained through common interface

### 4. **Interface Segregation Principle (ISP)**
✅ **COMPLIANT**
- Repository interfaces are focused and minimal:
  - `LeaveRepository`: Only 3 methods for leave-related queries
  - `AuditRepository`: Only 6 methods for audit operations
  - `BudgetRepository`: Only 4 methods for budget operations
- Clients depend only on methods they actually use
- No "fat interfaces" that force unnecessary dependencies

### 5. **Dependency Inversion Principle (DIP)**
✅ **COMPLIANT**
- All services depend on abstractions (interfaces), not concrete implementations:
  ```java
  public ClaimService(ClaimRepository claimRepo, ...) {
      this.claimRepository = claimRepo; // Interface dependency
  }
  ```
- High-level modules don't depend on low-level modules
- Both depend on abstractions
- Constructor injection enables dependency inversion

---

## 🎨 Design Patterns Used

### Creational Patterns

#### **Factory Method Pattern** - Claim Creation
**Purpose**: Create different types of expense claims based on category

**Participants**:
- `ClaimFactory` (Abstract Factory)
- `TravelClaimFactory`, `FoodClaimFactory`, `AccommodationClaimFactory`, `OtherClaimFactory` (Concrete Factories)
- `ClaimFactoryProducer` (Factory of Factories)

**Usage in Code**:
```java
// In ClaimService.submitClaim()
ClaimFactory factory = ClaimFactoryProducer.getFactory(request.getCategory());
ExpenseClaim claim = factory.createClaim(request);
```

**Benefits**:
- Encapsulates object creation logic
- Supports new claim categories without modifying existing code
- Promotes code reuse

### Behavioral Patterns

#### **Strategy Pattern** - Approval Workflows
**Purpose**: Handle different approval rules based on claim characteristics

**Participants**:
- `ApprovalStrategy` (Strategy Interface)
- `NormalApprovalStrategy` (< $10K claims)
- `HighValueApprovalStrategy` (≥ $10K claims)
- `TravelApprovalStrategy` (Travel-specific rules)
- `ApprovalStrategyContext` (Context holder)

**Strategy Selection Logic**:
```java
// In ApprovalService.processApproval()
if (claim.getAmount().doubleValue() >= 10000) {
    strategyContext.setStrategy(new HighValueApprovalStrategy());
} else if (claim.getCategory() == TRAVEL) {
    strategyContext.setStrategy(new TravelApprovalStrategy());
} else {
    strategyContext.setStrategy(new NormalApprovalStrategy());
}
```

#### **Observer Pattern** - Event Notifications
**Purpose**: Notify multiple stakeholders when claim events occur

**Participants**:
- `ClaimObserver` (Observer Interface)
- `EmailObserver` (Sends email notifications)
- `AuditObserver` (Logs to audit trail)
- `ClaimNotifier` (Subject/Publisher)

**Event Flow**:
```
ClaimNotifier.notifyClaimSubmitted(claim)
  → EmailObserver.onClaimSubmitted() - Send email
  → AuditObserver.onClaimSubmitted() - Log event
```

### Structural Patterns

#### **Adapter Pattern** - System Integration
**Purpose**: Bridge incompatible interfaces between subsystems

**Repository Adapters**:
- `ClaimRepositoryAdapter` - Adapts HRMS database to internal interface
- `EmployeeRepositoryAdapter` - Employee data access
- `BudgetRepositoryAdapter` - Budget operations
- `AuditRepositoryAdapter` - Audit logging
- `LeaveRepositoryAdapter` - Leave system integration
- `ReceiptRepositoryAdapter` - Document storage

**Payroll Integration**:
```java
public class PayrollSystemAdapter implements PayrollSystem {
    private ExternalPayrollAPI externalAPI = new ExternalPayrollAPI();

    @Override
    public boolean submitPayrollData(PayrollDataDTO data) {
        // Adapt internal DTO to external API format
        return externalAPI.sendPayrollData(convertToExternalFormat(data));
    }
}
```

#### **Facade Pattern** - Unified Interface
**Purpose**: Provide a unified interface to the subsystem

**Implementation**: `ExpenseSubsystemFacade`
- **Employee Methods**: `submitClaim()`, `viewMyClaims()`
- **Manager Methods**: `viewPendingClaims()`, `processApproval()`
- **HR Methods**: `getTimedOutClaims()`, `reassignTimedOutClaim()`
- **Integration Methods**: `getApprovedClaimsForPayroll()`, `isPayrollAvailable()`

---

## 💾 Data Models & Entities

### Entity Relationships

```
ExpenseClaim (1) ──→ (1) Employee
         │
         ├──→ (N) Receipt
         └──→ (1) Status (enum: ClaimStatus)

Employee (1) ──→ (N) ExpenseClaim
        │
        └──→ (1) Department ──→ (1) DepartmentBudget

ClaimApproval → ExpenseClaim + Employee
AuditLog → Employee + Action + Exception
Notification → Employee
```

### Core Entities

#### **ExpenseClaim**
```java
public class ExpenseClaim {
    private String claimId;
    private String employeeId;
    private BigDecimal amount;
    private ClaimStatus status; // PENDING, APPROVED, REJECTED
    private ExpenseCategory category; // TRAVEL, FOOD, ACCOMMODATION, OTHER
    private LocalDateTime submittedDate;
    private String description;
    private List<Receipt> receipts;
}
```

**Business Rules**:
- Amount must be > 0
- Cannot approve rejected claims
- Cannot reject approved claims
- Auto-initializes with PENDING status

#### **Employee**
```java
public class Employee {
    private String employeeId;
    private String name;
    private String department;
    private EmployeeRole role; // EMPLOYEE, MANAGER, HR
    private String managerId;
}
```

**Helper Methods**:
- `isManager()` - Checks if employee has MANAGER role
- `isHR()` - Checks if employee has HR role

#### **DepartmentBudget**
```java
public class DepartmentBudget {
    private String departmentId;
    private BigDecimal budgetLimit;
    private BigDecimal currentSpent;
}
```

**Key Methods**:
- `wouldExceedBudget(BigDecimal amount)` - Pre-approval check
- `addExpense(BigDecimal amount)` - Post-approval update
- `getRemainingBudget()` - Calculated property

### Enumerations

#### **ClaimStatus**
- `PENDING` - Initial state after submission
- `APPROVED` - Approved by manager
- `REJECTED` - Rejected by manager

#### **ExpenseCategory**
- `TRAVEL` - Travel expenses
- `FOOD` - Meal expenses
- `ACCOMMODATION` - Hotel/lodging
- `OTHER` - Miscellaneous expenses

#### **EmployeeRole**
- `EMPLOYEE` - Regular employee
- `MANAGER` - Department manager
- `HR` - HR personnel

---

## 🔄 Service Layer Architecture

### Service Responsibilities

#### **ClaimService**
**Purpose**: Handle claim submission and retrieval operations

**Key Methods**:
- `submitClaim(SubmitClaimRequest)` - Create new claim using Factory pattern
- `getClaim(String claimId)` - Retrieve specific claim
- `getEmployeeClaims(String employeeId)` - Get employee's claim history

**Design Patterns Used**:
- Factory Method (for claim creation)
- Observer (notifies on claim submission)

#### **ApprovalService**
**Purpose**: Manage claim approval workflow with strategy-based processing

**Key Methods**:
- `processApproval(ApprovalRequestDTO)` - Process approval/rejection
- `selectApprovalStrategy(ExpenseClaim)` - Choose appropriate strategy

**Strategy Selection**:
```java
private void selectApprovalStrategy(ExpenseClaim claim) {
    if (claim.getAmount().doubleValue() >= 10000) {
        strategyContext.setStrategy(new HighValueApprovalStrategy());
    } else if (claim.getCategory() == TRAVEL) {
        strategyContext.setStrategy(new TravelApprovalStrategy());
    } else {
        strategyContext.setStrategy(new NormalApprovalStrategy());
    }
}
```

#### **BudgetService**
**Purpose**: Validate and update department budgets

**Key Methods**:
- `checkBudget(String departmentId, BigDecimal amount)` - Pre-approval validation
- `updateBudgetOnApproval(String departmentId, BigDecimal amount)` - Post-approval update

#### **ValidationService**
**Purpose**: Centralize all business rule validations (SOLID: SRP)

**Key Methods**:
- `validateTravelClaim(String employeeId, LocalDate startDate, LocalDate endDate)`
- `validateApproverHierarchy(String claimId, String approverId)`

**Integration**: Uses `LeaveRepository` to check travel authorization

#### **AuditService**
**Purpose**: Log all system activities for compliance and debugging

**Key Methods**:
- `logAction(String employeeId, ActionType action, String details)`
- `logException(String employeeId, Exception exception)`
- `logSecurityAlert(String employeeId, String alertMessage)`

#### **NotificationService**
**Purpose**: Send notifications to relevant stakeholders

**Key Methods**:
- `sendNotification(String recipientId, String message)`
- `notifyFinance(String message)` - Specialized for finance team
- `notifyHR(String message)` - Specialized for HR team

---

## ⚠️ Exception Handling Framework

### Exception Hierarchy

```
ExpenseSubsystemException (Base)
├── InvalidEmployeeIdException
├── BudgetExceededException
├── TravelValidationFailedException
├── UnauthorizedApprovalException
├── InvalidApproverHierarchyException
├── PayrollServiceUnavailableException
├── DatabaseConnectionFailedException
└── ClaimNotFoundException
```

### Base Exception Class

```java
public class ExpenseSubsystemException extends Exception {
    private String errorCode;
    private ExceptionCategory category; // MAJOR, MINOR, WARNING

    public ExpenseSubsystemException(String message, String errorCode,
                                   ExceptionCategory category) {
        super(message);
        this.errorCode = errorCode;
        this.category = category;
    }
}
```

### Exception Categories

- **MAJOR**: System-critical errors (invalid employee, budget exceeded, DB connection failed)
- **MINOR**: Business rule violations (travel validation failed, unauthorized approval)
- **WARNING**: Non-critical issues

### Exception Handling in Facade

```java
public SubmitClaimResponse submitClaim(SubmitClaimRequest request) {
    try {
        return claimService.submitClaim(request);
    } catch (InvalidEmployeeIdException e) {
        auditService.logException(request.getEmployeeId(), e);
        notificationService.sendNotification("ADMIN",
            "Invalid employee: " + request.getEmployeeId());
        throw e;
    } catch (BudgetExceededException e) {
        auditService.logException(request.getEmployeeId(), e);
        notificationService.notifyFinance("Budget exceeded for department: " +
            employeeRepository.findById(request.getEmployeeId()).getDepartment());
        throw e;
    }
}
```

---

## 🔗 Integration Points

### External System Integration

#### **1. Payroll System Integration**
**Adapter Pattern**: `PayrollSystemAdapter` bridges internal interface to external API

**Integration Flow**:
1. Claim approved → `ApprovalService` calls `facade.sendToPayroll()`
2. `PayrollSystemAdapter.submitPayrollData()` converts internal DTO to external format
3. External API called with retry logic (3 attempts, exponential backoff)
4. Success/failure logged via `AuditService`

#### **2. Leave Management Integration**
**Purpose**: Validate travel claims against leave authorizations

**Interface**: `LeaveRepository`
- `isEmployeeOnLeave(String employeeId, LocalDate date)`
- `getLeaveDates(String employeeId, LocalDate start, LocalDate end)`
- `hasTravelAuthorization(String employeeId, LocalDate start, LocalDate end)`

**Usage in ValidationService**:
```java
public void validateTravelClaim(String employeeId, LocalDate start, LocalDate end) {
    if (!leaveRepository.hasTravelAuthorization(employeeId, start, end)) {
        throw new TravelValidationFailedException(
            "No travel authorization found for the specified period",
            "TRAVEL_AUTH_MISSING", MAJOR);
    }
}
```

#### **3. Central Database Integration**
**Pattern**: Repository interfaces implemented by central project

**Connectors** (Currently stub implementations):
- `CentralDBConnector` - Main database connection
- `HRConnector` - HR system integration
- `LeaveManagementConnector` - Leave system integration

### Data Transfer Objects (DTOs)

#### **SubmitClaimRequest**
```java
public class SubmitClaimRequest {
    @NotNull @NotBlank
    private String employeeId;

    @NotNull @Positive
    private BigDecimal amount;

    @NotNull
    private ExpenseCategory category;

    @NotBlank @Size(max = 500)
    private String description;

    private List<MultipartFile> receipts; // For file uploads
}
```

#### **PayrollDataDTO**
```java
public class PayrollDataDTO {
    private String employeeId;
    private String claimId;
    private BigDecimal amount;
    private LocalDate approvalDate;
    private String department;
}
```

---

## 🧪 Testing Strategy

### Test Structure

```
src/test/java/com/pesu/expensesubsystem/
├── ApprovalServiceTest.java
├── BudgetServiceTest.java
├── ClaimServiceTest.java
├── ExceptionHandlingTest.java
└── ExpenseSubsystemTest.java
```

### Testing Approach

#### **Unit Testing with Mocks**
- Mock repositories enable isolated unit testing
- No actual database calls during tests
- Dependency injection allows mock substitution

#### **Test Categories**

1. **Happy Path Tests**
   - Valid claim submission
   - Successful approval
   - Budget validation within limits

2. **Exception Tests**
   - Invalid employee ID
   - Budget exceeded
   - Unauthorized approval attempts

3. **Integration Tests**
   - End-to-end claim processing
   - Observer notification verification
   - Strategy pattern behavior

4. **Boundary Tests**
   - Amount limits ($10K threshold)
   - Empty collections
   - Null parameter handling

### Mock Repository Implementation

```java
public class MockClaimRepository implements ClaimRepository {
    private ConcurrentHashMap<String, ExpenseClaim> claims = new ConcurrentHashMap<>();

    @Override
    public ExpenseClaim save(ExpenseClaim claim) {
        claims.put(claim.getClaimId(), claim);
        return claim;
    }

    @Override
    public Optional<ExpenseClaim> findById(String claimId) {
        return Optional.ofNullable(claims.get(claimId));
    }
}
```

---

## 📚 Code Quality & Documentation

### Javadoc Standards

#### **Class-Level Documentation**
```java
/**
 * Service responsible for handling expense claim approvals using Strategy pattern.
 *
 * This service implements different approval strategies based on claim amount and category:
 * - NormalApprovalStrategy: Claims < $10,000
 * - HighValueApprovalStrategy: Claims ≥ $10,000
 * - TravelApprovalStrategy: Travel category claims
 *
 * @author Expense Management Team
 * @version 1.0
 * @since 2024
 */
public class ApprovalService {
```

#### **Method-Level Documentation**
```java
/**
 * Processes claim approval or rejection using appropriate strategy.
 *
 * This method:
 * 1. Validates the approver's authority
 * 2. Selects appropriate approval strategy based on claim characteristics
 * 3. Executes the approval/rejection logic
 * 4. Updates budget if approved
 * 5. Sends notifications to relevant stakeholders
 *
 * @param request DTO containing approval details
 * @return ApprovalResult with status and any error messages
 * @throws UnauthorizedApprovalException if approver lacks authority
 * @throws BudgetExceededException if approval would exceed budget
 * @throws InvalidApproverHierarchyException if approver not in hierarchy
 */
public ApprovalResult processApproval(ApprovalRequestDTO request) {
```

### Code Comments for Complex Logic

```java
// Strategy Selection Logic - GRASP: Polymorphism
// Different approval rules based on claim characteristics
// This design follows Open/Closed Principle - new strategies can be added
// without modifying this selection logic
private void selectApprovalStrategy(ExpenseClaim claim) {
    if (claim.getAmount().doubleValue() >= 10000) {
        // High-value claims require additional scrutiny
        strategyContext.setStrategy(new HighValueApprovalStrategy());
    } else if (claim.getCategory() == TRAVEL) {
        // Travel claims need leave authorization validation
        strategyContext.setStrategy(new TravelApprovalStrategy());
    } else {
        // Standard approval process for normal claims
        strategyContext.setStrategy(new NormalApprovalStrategy());
    }
}
```

### Business Rule Documentation

```java
/**
 * BUSINESS RULE: Travel claims require leave authorization
 *
 * According to company policy, employees must have approved leave
 * before submitting travel expense claims. This prevents unauthorized
 * travel expenses and ensures compliance with travel policies.
 *
 * Integration: Checks with Leave Management Subsystem
 */
public void validateTravelClaim(String employeeId, LocalDate start, LocalDate end) {
    if (!leaveRepository.hasTravelAuthorization(employeeId, start, end)) {
        throw new TravelValidationFailedException(
            "Travel claims require prior leave authorization. " +
            "Please ensure you have approved leave for the travel period.",
            "TRAVEL_AUTH_MISSING", MAJOR);
    }
}
```

---

## ⚙️ Setup & Configuration

### Maven Dependencies

```xml
<dependencies>
    <!-- Spring Retry for resilience -->
    <dependency>
        <groupId>org.springframework.retry</groupId>
        <artifactId>spring-retry</artifactId>
        <version>2.0.4</version>
    </dependency>

    <!-- Hibernate for ORM -->
    <dependency>
        <groupId>org.hibernate</groupId>
        <artifactId>hibernate-core</artifactId>
        <version>5.6.15.Final</version>
    </dependency>

    <!-- Jackson for JSON processing -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.15.3</version>
    </dependency>

    <!-- JUnit 5 for testing -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.10.1</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### Repository Interface Implementation

Other teams must provide implementations:

```java
// Example implementation structure
public class CentralDBClaimRepository implements ClaimRepository {
    @Autowired
    private EntityManager entityManager;

    @Override
    public ExpenseClaim save(ExpenseClaim claim) {
        entityManager.persist(claim);
        return claim;
    }

    @Override
    public Optional<ExpenseClaim> findById(String claimId) {
        return Optional.ofNullable(
            entityManager.find(ExpenseClaim.class, claimId));
    }
}
```

### Facade Initialization

```java
// Initialize with concrete implementations
ClaimRepository claimRepo = new CentralDBClaimRepository();
EmployeeRepository empRepo = new CentralDBEmployeeRepository();
BudgetRepository budgetRepo = new CentralDBBudgetRepository();
AuditRepository auditRepo = new CentralDBAuditRepository();
LeaveRepository leaveRepo = new CentralDBLeaveRepository();
ReceiptRepository receiptRepo = new CentralDBReceiptRepository();

// Create facade with dependencies
ExpenseSubsystemFacade facade = new ExpenseSubsystemFacade(
    claimRepo, empRepo, budgetRepo, auditRepo, leaveRepo, receiptRepo
);
```

---

## 💡 Usage Examples

### Employee Submitting a Claim

```java
// Employee submits travel expense claim
SubmitClaimRequest request = new SubmitClaimRequest();
request.setEmployeeId("EMP001");
request.setAmount(new BigDecimal("2500.00"));
request.setCategory(TRAVEL);
request.setDescription("Conference travel to Bangalore");
request.setReceipts(receiptFiles);

SubmitClaimResponse response = facade.submitClaim(request);
if (response.isSuccess()) {
    System.out.println("Claim submitted successfully: " + response.getClaimId());
}
```

### Manager Processing Approval

```java
// Manager approves pending claim
ApprovalRequestDTO approval = new ApprovalRequestDTO();
approval.setClaimId("CLAIM-2024-001");
approval.setApproverId("MGR001");
approval.setAction(APPROVE);
approval.setComments("Approved for conference attendance");

ApprovalResult result = facade.processApproval(approval);
```

### HR Monitoring System

```java
// HR checks for timed-out claims
List<ExpenseClaim> timedOutClaims = facade.getTimedOutClaims();
for (ExpenseClaim claim : timedOutClaims) {
    // Reassign to another manager
    facade.reassignTimedOutClaim(claim.getClaimId(), "MGR002");
}
```

### Integration with Payroll

```java
// Get approved claims for payroll processing
List<PayrollDataDTO> approvedClaims = facade.getApprovedClaimsForPayroll();
for (PayrollDataDTO payrollData : approvedClaims) {
    // Send to payroll system
    boolean success = facade.sendToPayroll(payrollData);
    if (success) {
        // Mark as processed
        facade.markPayrollProcessed(payrollData.getClaimId());
    }
}
```

---

## 🎓 Study Guide for Review

### Key Concepts to Master

1. **Design Patterns**: Understand implementation and benefits of each pattern used
2. **GRASP Principles**: Explain how each principle is applied in the design
3. **SOLID Compliance**: Identify where principles are followed and any violations
4. **Exception Handling**: Explain the hierarchy and error handling strategy
5. **Integration Patterns**: How Adapter pattern enables subsystem communication
6. **Layered Architecture**: Benefits of separation of concerns
7. **Repository Pattern**: How it enables testability and flexibility

### Common Exam Questions

1. **Design Patterns**: Explain Strategy pattern implementation for approval workflow
2. **GRASP**: How does Information Expert principle guide service design?
3. **SOLID**: Why does ExpenseSubsystemFacade violate SRP and how to fix it?
4. **Exception Handling**: Design the exception hierarchy for a new subsystem
5. **Integration**: How would you integrate with a new external system?

### Code Reading Practice

- Trace a claim from submission to payroll integration
- Follow the strategy selection logic in ApprovalService
- Understand how Observer pattern notifies stakeholders
- Analyze Factory pattern usage for claim creation

---

**Prepared for PES University - UE23CS352B Object Oriented Analysis and Design**
**Team: Expense Management Subsystem**
**Date: April 2026**
