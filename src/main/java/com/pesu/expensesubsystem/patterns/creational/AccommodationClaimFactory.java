package com.pesu.expensesubsystem.patterns.creational;

import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.CategoryType;
import java.math.BigDecimal;
import java.time.LocalDate;

public class AccommodationClaimFactory implements ClaimFactory {
    @Override
    public ExpenseClaim createClaim(String employeeId, BigDecimal amount, 
                                   LocalDate expenseDate, String description) {
        ExpenseClaim claim = new ExpenseClaim();
        claim.setEmployeeId(employeeId);
        claim.setAmount(amount);
        claim.setExpenseDate(expenseDate);
        claim.setDescription(description);
        claim.setCategory(CategoryType.ACCOMMODATION);
        return claim;
    }
    
    @Override
    public CategoryType getCategoryType() { return CategoryType.ACCOMMODATION; }
}