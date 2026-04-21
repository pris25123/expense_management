package com.pesu.expensesubsystem.repository;

import com.pesu.expensesubsystem.entity.Receipt;
import java.util.List;
import java.util.Optional;

/**
 * INTERFACE ONLY - Implementation provided by central project with shared DB
 */
public interface ReceiptRepository {
    Receipt save(Receipt receipt);
    Optional<Receipt> findById(Long receiptId);
    List<Receipt> findByClaimId(Long claimId);
    void delete(Long receiptId);
    void deleteByClaimId(Long claimId);
}