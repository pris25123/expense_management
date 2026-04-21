package com.pesu.expensesubsystem.patterns.behavioral;

import com.pesu.expensesubsystem.entity.ExpenseClaim;

public interface ClaimObserver {
    void onClaimStatusChanged(ExpenseClaim claim);
    void onClaimSubmitted(ExpenseClaim claim);
}