package com.pesu.expensesubsystem.adapter;

import com.pesu.expensesubsystem.repository.LeaveRepository;
import com.hrms.db.repositories.Expense_Management.ExpenseLeaveRepositoryImpl;
import java.time.LocalDate;
import java.util.List;

public class LeaveRepositoryAdapter implements LeaveRepository {
    private final ExpenseLeaveRepositoryImpl impl = new ExpenseLeaveRepositoryImpl();

    @Override public boolean isEmployeeOnLeave(String id, LocalDate date) { return impl.isEmployeeOnLeave(id, date); }
    @Override public List<LocalDate> getLeaveDates(String id, LocalDate s, LocalDate e) { return impl.getLeaveDates(id, s, e); }
    @Override public boolean hasTravelAuthorization(String id, LocalDate date) { return impl.hasTravelAuthorization(id, date); }
}
