package com.pesu.expensesubsystem.mock;

import com.pesu.expensesubsystem.entity.Receipt;
import com.pesu.expensesubsystem.repository.ReceiptRepository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MockReceiptRepository implements ReceiptRepository {
    private static final Map<Long, Receipt> database = new ConcurrentHashMap<>();
    
    @Override public Receipt save(Receipt r) { database.put(r.getReceiptId(), r); return r; }
    @Override public Optional<Receipt> findById(Long id) { return Optional.ofNullable(database.get(id)); }
    @Override public List<Receipt> findByClaimId(Long id) { return database.values().stream().filter(r -> r.getClaimId().equals(id)).collect(java.util.stream.Collectors.toList()); }
    @Override public void delete(Long id) { database.remove(id); }
    @Override public void deleteByClaimId(Long id) {}
}
