package com.pesu.expensesubsystem.mock;

import com.pesu.expensesubsystem.entity.AuditLog;
import com.pesu.expensesubsystem.enums.ActionType;
import com.pesu.expensesubsystem.repository.AuditRepository;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class MockAuditRepository implements AuditRepository {
    private static final Map<Long, AuditLog> database = new ConcurrentHashMap<>();
    private static Long currentId = 1L;
    
    @Override public AuditLog save(AuditLog log) { log.setLogId(currentId++); database.put(log.getLogId(), log); return log; }
    @Override public List<AuditLog> findByEmployeeId(String id) {
        return database.values().stream()
                .filter(log -> log.getEmployeeId().equals(id))
                .collect(Collectors.toList());
    }
    @Override public List<AuditLog> findByClaimId(Long id) {
        return database.values().stream()
                .filter(log -> log.getClaimId() != null && log.getClaimId().equals(id))
                .collect(Collectors.toList());
    }
    @Override public List<AuditLog> findByAction(ActionType a) {
        return database.values().stream()
                .filter(log -> log.getAction() == a)
                .collect(Collectors.toList());
    }
    @Override public List<AuditLog> findByDateRange(LocalDateTime f, LocalDateTime t) {
        return database.values().stream()
                .filter(log -> !log.getTimestamp().isBefore(f) && !log.getTimestamp().isAfter(t))
                .collect(Collectors.toList());
    }
    @Override public List<AuditLog> findAll() { return new ArrayList<>(database.values()); }
}
