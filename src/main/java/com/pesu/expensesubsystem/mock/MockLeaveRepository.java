package com.pesu.expensesubsystem.mock;

import com.pesu.expensesubsystem.repository.LeaveRepository;
import java.time.LocalDate;
import java.util.*;

public class MockLeaveRepository implements LeaveRepository {
    @Override public boolean isEmployeeOnLeave(String id, LocalDate date) { return false; }
    @Override public List<LocalDate> getLeaveDates(String id, LocalDate s, LocalDate e) { return new ArrayList<>(); }
    @Override public boolean hasTravelAuthorization(String id, LocalDate date) { return true; }
}
