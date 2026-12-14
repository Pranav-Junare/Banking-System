package com.pranavjunare.Banking_System.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;

@Getter
@Entity
@Table(name = "transactions", indexes = @Index(name = "idx_transactions_created_at", columnList = "created_at"))
public class BankTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id", foreignKey = @ForeignKey(name = "fk_transactions_from_account"))
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id", foreignKey = @ForeignKey(name = "fk_transactions_to_account"))
    private Account toAccount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 16)
    private String type;

    @Column(nullable = false, length = 16)
    private String status;

    @Column(name = "initiated_by", nullable = false, length = 190)
    private String initiatedBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected BankTransaction() { }

    public BankTransaction(Account fromAccount, Account toAccount, BigDecimal amount, String type, String initiatedBy) {
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.type = type;
        this.status = "SUCCESS";
        this.initiatedBy = initiatedBy;
        this.createdAt = Instant.now();
    }
}
