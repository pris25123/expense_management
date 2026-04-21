package com.pesu.expensesubsystem.patterns.creational;

import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.CategoryType;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface ClaimFactory {
    ExpenseClaim createClaim(String employeeId, BigDecimal amount, 
                            LocalDate expenseDate, String description);
    CategoryType getCategoryType();
}