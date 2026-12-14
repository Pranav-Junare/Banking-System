package com.pranavjunare.Banking_System.repo;
import com.pranavjunare.Banking_System.entity.BankTransaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
    Page<BankTransaction> findByFromAccount_IdOrToAccount_IdOrderByCreatedAtDesc(Long fromId, Long toId, Pageable pageable);
}
