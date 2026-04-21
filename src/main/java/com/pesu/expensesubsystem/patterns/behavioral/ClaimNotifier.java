package com.pesu.expensesubsystem.patterns.behavioral;

import com.pesu.expensesubsystem.entity.ExpenseClaim;
import java.util.ArrayList;
import java.util.List;

public class ClaimNotifier {
    private final List<ClaimObserver> observers = new ArrayList<>();
    
    public void attach(ClaimObserver observer) { observers.add(observer); }
    public void detach(ClaimObserver observer) { observers.remove(observer); }
    
    public void notifyClaimSubmitted(ExpenseClaim claim) {
        observers.forEach(o -> o.onClaimSubmitted(claim));
    }
    
    public void notifyStatusChanged(ExpenseClaim claim) {
        observers.forEach(o -> o.onClaimStatusChanged(claim));
    }
}