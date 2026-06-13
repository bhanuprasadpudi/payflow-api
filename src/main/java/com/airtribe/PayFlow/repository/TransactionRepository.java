package com.airtribe.PayFlow.repository;

import com.airtribe.PayFlow.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
