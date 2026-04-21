package com.pesu.expensesubsystem.repository;

import java.time.LocalDate;
import java.util.List;

/**
 * INTERFACE ONLY - This connects to the LEAVE MANAGEMENT subsystem
 * 
 * Implementation will call the Leave subsystem's API (not your DB)
 */
public interface LeaveRepository {
    boolean isEmployeeOnLeave(String employeeId, LocalDate date);

    List<LocalDate> getLeaveDates(String employeeId, LocalDate start, LocalDate end);

    boolean hasTravelAuthorization(String employeeId, LocalDate date);
}