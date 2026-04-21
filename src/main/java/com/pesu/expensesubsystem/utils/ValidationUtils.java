package com.pesu.expensesubsystem.utils;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ValidationUtils {
    
    public static boolean isPositiveAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public static boolean isValidDateRange(LocalDate start, LocalDate end) {
        return start != null && end != null && !end.isBefore(start);
    }
    
    public static boolean isValidEmployeeId(String employeeId) {
        return employeeId != null && !employeeId.trim().isEmpty();
    }
}