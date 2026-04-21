package com.pesu.expensesubsystem.adapter;

import com.pesu.expensesubsystem.entity.Receipt;
import com.pesu.expensesubsystem.repository.ReceiptRepository;
import com.hrms.db.repositories.Expense_Management.ExpenseReceiptRepositoryImpl;
import java.util.List;
import java.util.Optional;

public class ReceiptRepositoryAdapter implements ReceiptRepository {
    private final ExpenseReceiptRepositoryImpl impl = new ExpenseReceiptRepositoryImpl();
    
    @Override
    public Receipt save(Receipt r) { return impl.save(r); }
    
    @Override
    public Optional<Receipt> findById(Long id) { return impl.findById(id); }
    
    @Override
    public List<Receipt> findByClaimId(Long id) { return impl.findByClaimId(id); }
    
    @Override
    public void delete(Long id) { impl.delete(id); }
    
    @Override
    public void deleteByClaimId(Long id) { impl.deleteByClaimId(id); }
}
